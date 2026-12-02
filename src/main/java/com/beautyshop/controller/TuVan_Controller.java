package com.beautyshop.controller;

import com.beautyshop.dto.TuVan_Form;
import com.beautyshop.service.TuVan_Service;
import com.beautyshop.service.NguCanhTuVan;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import com.beautyshop.ai.ChatMetrics_Config;
import com.beautyshop.ai.AiMetrics.Refusal;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.Serializable;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import com.beautyshop.service.LichSuTuVan_Service;
import com.beautyshop.security.PhienNguoiDung;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.WebUtils;

@Controller
@RequestMapping("/chat")
class TuVan_Controller {
    private static final String SESSION_KEY = TuVan_Controller.class.getName() + ".rate";
    private static final String CONTEXT = TuVan_Controller.class.getName() + ".context";
    private final TuVan_Service tuVanService;
    private CuaSo toanUngDung = new CuaSo(0, 0);

    private final Optional<LichSuTuVan_Service> lichSu;
    TuVan_Controller(TuVan_Service tuVanService, Optional<LichSuTuVan_Service> lichSu) {
        this.tuVanService = tuVanService;
        this.lichSu = lichSu;
    }
    private boolean composer(PhienNguoiDung user, String id, HttpSession session, Model model) {
        if (lichSu.isEmpty() || !lichSu.get().customer(user)) return false;
        model.addAttribute("historyCustomer",true);
        if (id==null || !id.matches("[a-f0-9]{24}")) return false;
        model.addAttribute("historyId",id);
        model.addAttribute("historyKey",KhoaLichSu.issue(session,user.getMaNguoiDung(),"send/"+id,UUID.randomUUID().toString()));
        return true;
    }

    @GetMapping
    String chat(CsrfToken csrf, Model model, @AuthenticationPrincipal PhienNguoiDung user,
                @RequestParam(required=false) String cuoc, HttpSession session) {
        model.addAttribute("aiConfigured", tuVanService.daCauHinh());
        composer(user,cuoc,session,model);
        // The composer is rendered after the transcript. Resolve CSRF before the view can flush.
        csrf.getToken();
        model.addAttribute("form", new TuVan_Form());
        return "chat/index";
    }

    @PostMapping
    String hoi(@Valid @ModelAttribute("form") TuVan_Form form, BindingResult errors,
               HttpSession session, HttpServletRequest request, HttpServletResponse response, Model model, @AuthenticationPrincipal PhienNguoiDung user,
               @RequestParam(required=false) String cuoc, @RequestParam(required=false) String khoa) {
        Instant asked = Instant.now();
        boolean save = composer(user,cuoc,session,model);
        if (!errors.hasErrors()) {
            if (choPhep(session)) {
                String input=form.getCauHoi().strip();
                String owner=user!=null?"account:"+user.getMaNguoiDung():request.getUserPrincipal()==null?"guest":
                    "principal:"+UUID.nameUUIDFromBytes(request.getUserPrincipal().getName().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                String thread=cuoc!=null && cuoc.matches("[a-f0-9]{24}")?cuoc:"";
                NguCanhTuVan context;
                synchronized(WebUtils.getSessionMutex(session)){
                    context=session.getAttribute(CONTEXT) instanceof NguCanhTuVan c && c.usable(owner,thread)
                        ? c : NguCanhTuVan.start(owner,thread);
                    session.setAttribute(CONTEXT,context);
                }
                var traLoi = tuVanService.hoi(context.question(input));
                synchronized(WebUtils.getSessionMutex(session)){
                    if(!traLoi.tuChoi() && session.getAttribute(CONTEXT)==context)
                        session.setAttribute(CONTEXT,context.next(input,traLoi));
                }
                model.addAttribute("traLoi", traLoi);
                if (!traLoi.tuChoi()) {
                    model.addAttribute("cauHoiHienThi", input);
                    if (save) {
                        String key=KhoaLichSu.read(session,user.getMaNguoiDung(),"send/"+cuoc,khoa);
                        String notice=key==null ? "Biểu mẫu đã hết hiệu lực. Lượt này chưa lưu."
                            : lichSu.orElseThrow().save(user,cuoc,UUID.fromString(key),input,asked,traLoi);
                        model.addAttribute("historyNotice",notice);
                    }
                    model.addAttribute("chatAccepted", true);
                } else {
                    request.setAttribute(ChatMetrics_Config.REFUSED, Refusal.CONTENT);
                }
            } else {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setHeader("Retry-After", "60");
                errors.reject("chat.rate", "Bạn vừa gửi nhiều câu hỏi. Vui lòng thử lại sau một phút.");
            }
        }
        if (errors.hasFieldErrors()) request.setAttribute(ChatMetrics_Config.REFUSED, Refusal.VALIDATION);
        return "chat/index";
    }

    private boolean choPhep(HttpSession session) {
        long bayGio = System.currentTimeMillis();
        synchronized (WebUtils.getSessionMutex(session)) {
            var cucBo = session.getAttribute(SESSION_KEY) instanceof CuaSo cuaSo && bayGio < cuaSo.hetLuc()
                ? cuaSo : new CuaSo(bayGio + 60_000, 0);
            if (cucBo.soLuong() >= 6 || !choPhepToanUngDung(bayGio)) {
                return false;
            }
            session.setAttribute(SESSION_KEY, new CuaSo(cucBo.hetLuc(), cucBo.soLuong() + 1));
            return true;
        }
    }

    @PostMapping("/reset")
    String reset(HttpSession session){
        synchronized(WebUtils.getSessionMutex(session)){session.removeAttribute(CONTEXT);}
        return "redirect:/chat";
    }

    private synchronized boolean choPhepToanUngDung(long bayGio) {
        if (bayGio >= toanUngDung.hetLuc()) {
            toanUngDung = new CuaSo(bayGio + 60_000, 0);
        }
        if (toanUngDung.soLuong() >= 30) {
            return false;
        }
        toanUngDung = new CuaSo(toanUngDung.hetLuc(), toanUngDung.soLuong() + 1);
        return true;
    }

    private record CuaSo(long hetLuc, int soLuong) implements Serializable {}
}
