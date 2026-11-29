package com.beautyshop.controller;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.LichSuTuVan_Service;
import com.mongodb.MongoException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account/chat-history")
class LichSuTuVan_Controller {
    private final LichSuTuVan_Service history;
    LichSuTuVan_Controller(LichSuTuVan_Service history) { this.history=history; }
    @GetMapping
    String list(@AuthenticationPrincipal PhienNguoiDung user,@RequestParam(required=false) String cursor,
                HttpSession session,Model model) {
        String before=cursor(session,user,"list",cursor);
        var page=history.list(user,before);
        model.addAttribute("conversations",page.rows());
        next(session,user,"list",page.next(),model);
        return "chat/history";
    }
    @PostMapping
    String create(@AuthenticationPrincipal PhienNguoiDung user) {
        return "redirect:/chat?cuoc="+history.create(user);
    }
    @GetMapping("/{id:[a-f0-9]{24}}")
    String detail(@AuthenticationPrincipal PhienNguoiDung user,@PathVariable String id,
                  @RequestParam(required=false) String cursor,HttpSession session,Model model,HttpServletResponse response) {
        String before=cursor(session,user,id,cursor);
        var page=history.detail(user,id,before==null?33:Integer.parseInt(before));
        if(page==null) return missing(response,model);
        model.addAttribute("conversation",id);
        model.addAttribute("turns",page.rows());
        next(session,user,id,page.next(),model);
        return "chat/history";
    }
    @PostMapping("/{id:[a-f0-9]{24}}/delete")
    String delete(@AuthenticationPrincipal PhienNguoiDung user,@PathVariable String id,@RequestParam boolean confirm,
                  RedirectAttributes flash,HttpServletResponse response,Model model) {
        if(!confirm) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if(!history.delete(user,id)) return missing(response,model);
        flash.addFlashAttribute("historyNotice","Cuộc đang được xóa. Nội dung đã bị chặn truy cập.");
        return "redirect:/account/chat-history";
    }
    private String missing(HttpServletResponse response,Model model) {
        response.setStatus(404);
        model.addAttribute("historyError","Cuộc không khả dụng, đã hết hạn hoặc đang được xóa.");
        return "chat/history";
    }
    private String cursor(HttpSession session,PhienNguoiDung user,String scope,String token) {
        if(!history.customer(user)) throw new org.springframework.security.access.AccessDeniedException("Customer");
        if(token==null) return null;
        String value=KhoaLichSu.read(session,user.getMaNguoiDung(),scope,token);
        if(value==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return value;
    }
    private void next(HttpSession session,PhienNguoiDung user,String scope,String value,Model model) {
        if(value!=null) model.addAttribute("next",KhoaLichSu.issue(session,user.getMaNguoiDung(),scope,value));
    }
    @ExceptionHandler({MongoException.class,DataAccessException.class,IllegalStateException.class})
    String unavailable(HttpServletResponse response,Model model) {
        response.setStatus(503);
        model.addAttribute("historyError","Chưa thể tải hoặc cập nhật lịch sử. Vui lòng thử lại.");
        return "chat/history";
    }
}
