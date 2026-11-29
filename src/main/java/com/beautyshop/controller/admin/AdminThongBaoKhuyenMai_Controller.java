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

    AdminThongBaoKhuyenMai_Controller(ThongBaoKhuyenMai_Service thongBao) {
        this.thongBao = thongBao;
    }

    @GetMapping
    String soan(Model model) {
        model.addAttribute("form", new ThongBaoKhuyenMai_Form("", "", "", Kieu.ALL_ACTIVE, ""));
        return "notification/compose";
    }

    @PostMapping
    String tao(@Valid @ModelAttribute("form") ThongBaoKhuyenMai_Form form, BindingResult errors, Model model) {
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
    String xemTruoc(@PathVariable UUID ma, Model model) {
        model.addAttribute("trang", thongBao.xemTruoc(ma));
        return "notification/preview";
    }

    @PostMapping("/{ma}/send")
    String gui(@PathVariable UUID ma, @RequestParam String phienBan, RedirectAttributes flash) {
        try {
            flash.addFlashAttribute("message", "Đã gửi đến " + thongBao.gui(ma, phienBan) + " khách hàng.");
        } catch (ResponseStatusException e) {
            if (e.getStatusCode() != HttpStatus.CONFLICT) throw e;
            flash.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/admin/notifications/" + ma;
    }
}
