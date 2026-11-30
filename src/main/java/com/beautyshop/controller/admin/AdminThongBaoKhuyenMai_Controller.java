package com.beautyshop.controller.admin;

import com.beautyshop.dto.ThongBaoKhuyenMai_Form;
import com.beautyshop.dto.ThongBaoKhuyenMai_Form.Kieu;
import com.beautyshop.service.ThongBaoKhuyenMai_Service;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/notifications")
class AdminThongBaoKhuyenMai_Controller {
    private final ThongBaoKhuyenMai_Service thongBao;

    private final com.beautyshop.service.ThuQuangCao_Service thu;
    private final com.beautyshop.service.GuiThuQuangCao_Worker worker;
    AdminThongBaoKhuyenMai_Controller(ThongBaoKhuyenMai_Service thongBao, com.beautyshop.service.ThuQuangCao_Service thu, com.beautyshop.service.GuiThuQuangCao_Worker worker) {
        this.worker=worker;
        this.thongBao = thongBao;
        this.thu=thu;
    }

    @ModelAttribute("choPhepEmail")
    boolean choPhepEmail() { return worker.sanSang(); }

    @GetMapping
    String soan(@RequestParam(required=false) Long voucher, Model model) {
        model.addAttribute("ganDay",thongBao.ganDay());
        String tieuDe="";
        try {
            if (voucher!=null) tieuDe="Ưu đãi "+thu.voucher(voucher).get("ma_ap_dung");
        } catch (IllegalArgumentException invalid) { model.addAttribute("error",invalid.getMessage()); voucher=null; }
        model.addAttribute("form", new ThongBaoKhuyenMai_Form(tieuDe,"","",Kieu.ALL_ACTIVE,"",ThongBaoKhuyenMai_Form.Kenh.WEB,"Khuyến mãi",voucher,false,false,null,null));
        return "notification/compose";
    }

    @PostMapping
    String tao(@Valid @ModelAttribute("form") ThongBaoKhuyenMai_Form form, BindingResult errors, @RequestParam(required=false) String destinationMode, Model model) {
        if (form==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Thông tin chiến dịch không hợp lệ.");
        if ("product".equals(destinationMode) && (form.duongDan() == null || !form.duongDan().startsWith("/products/"))) {
            model.addAttribute("error", "Chọn một sản phẩm làm trang đích.");
            return "notification/compose";
        }
        if (errors.hasErrors()) {
            model.addAttribute("error", "Kiểm tra nhóm người nhận và giới hạn độ dài của nội dung.");
            return "notification/compose";
        }
        try {
            return "redirect:/admin/notifications/" + thongBao.taoBanNhap(form);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "notification/compose";
        }
    }

    @GetMapping("/{ma}")
    String xemTruoc(@PathVariable UUID ma, Model model,jakarta.servlet.http.HttpSession session) {
        var trang=thongBao.xemTruoc(ma);
        session.setAttribute("preview-"+ma,trang.phienBan());
        if (!trang.chienDich().kenh().equals("WEB") && trang.chienDich().ngayGui()==null) {
            model.addAttribute("thongKe",thu.thongKe(trang.chienDich()));
            try { model.addAttribute("thuMau",worker.xemTruoc(trang.chienDich(),thu.voucher(trang.chienDich().maPhieu()))); }
            catch (IllegalArgumentException ex) { model.addAttribute("error",ex.getMessage()); }
        }
        model.addAttribute("trang", trang);
        return "notification/preview";
    }

    @PostMapping("/{ma}/cancel-email")
    String huyHang(@PathVariable UUID ma, @org.springframework.security.core.annotation.AuthenticationPrincipal
                   com.beautyshop.security.PhienNguoiDung user, RedirectAttributes flash) {
        thongBao.xemTruoc(ma);
        flash.addFlashAttribute("message","Đã hủy "+thu.huyHang(ma.toString(),user.getMaNguoiDung())+" email đang chờ.");
        return "redirect:/admin/notifications/"+ma;
    }

    @PostMapping("/{ma}/send")
    String gui(@PathVariable UUID ma, @RequestParam String phienBan, @RequestParam(defaultValue="false") boolean tatCa, jakarta.servlet.http.HttpSession session, RedirectAttributes flash) {
        try {
            if (!phienBan.equals(session.getAttribute("preview-"+ma))) throw new IllegalArgumentException("Vui lòng xem trước chiến dịch.");
            if (thongBao.xemTruoc(ma).chienDich().kieuNguoiNhan()==Kieu.ALL_ACTIVE && !tatCa)
                throw new IllegalArgumentException("Xác nhận gửi đến toàn bộ nhóm đủ điều kiện.");
            flash.addFlashAttribute("message", "Đã ghi nhận chiến dịch cho " + thongBao.gui(ma, phienBan) + " khách hàng.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        } catch (ResponseStatusException e) {
            if (e.getStatusCode() != HttpStatus.CONFLICT) throw e;
            flash.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/admin/notifications/" + ma;
    }
}
