package com.beautyshop.controller.admin;

import com.beautyshop.dto.HoanTien_Form;
import com.beautyshop.service.HoanTien_Service;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders/{id}/refunds")
class AdminHoanTien_Controller {
    private final HoanTien_Service hoanTien;

    AdminHoanTien_Controller(HoanTien_Service hoanTien) {
        this.hoanTien = hoanTien;
    }

    @GetMapping
    String xem(@PathVariable long id, Model model) {
        var trang = hoanTien.xemAdmin(id);
        model.addAttribute("trang", trang);
        model.addAttribute("quanTri", true);
        model.addAttribute("maDon", id);
        model.addAttribute("khoaTheoLan", trang.coTheTao().stream()
            .collect(java.util.stream.Collectors.toMap(lan -> lan.maLanThanhToan(), lan -> UUID.randomUUID())));
        return "order/refunds";
    }

    @PostMapping("/{maHoan}/verify-cod")
    String xacMinhCod(@PathVariable long id, @PathVariable UUID maHoan, RedirectAttributes flash) {
        if (hoanTien.xacMinhCod(id, maHoan)) {
            flash.addFlashAttribute("message", "Đã ghi nhận chứng từ thực chi COD đã xác minh.");
        } else {
            flash.addFlashAttribute("error", "Chưa xác minh được chứng từ thực chi. Yêu cầu tiếp tục chờ đối soát.");
        }
        return "redirect:/admin/orders/" + id + "/refunds";
    }

    @PostMapping
    String tao(@PathVariable long id, @Valid HoanTien_Form form, BindingResult errors, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        try {
            hoanTien.tao(id, form.maLan(), form.khoa());
            flash.addFlashAttribute("message", "Yêu cầu hoàn đã được ghi nhận để theo dõi.");
        } catch (ResponseStatusException e) {
            if (e.getStatusCode() != HttpStatus.CONFLICT) throw e;
            flash.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/admin/orders/" + id + "/refunds";
    }
}
