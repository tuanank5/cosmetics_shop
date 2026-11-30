package com.beautyshop.controller;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.ThuQuangCao_Service;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TuyChonThu_Controller {
    private final ThuQuangCao_Service thu;
    public TuyChonThu_Controller(ThuQuangCao_Service thu) { this.thu=thu; }
    @GetMapping("/account/notification-preferences")
    String xem(@AuthenticationPrincipal PhienNguoiDung user, Model model) {
        model.addAttribute("pref",thu.tuyChon(user.getMaNguoiDung()));
        return "notification/preferences";
    }
    @PostMapping("/account/notification-preferences")
    String luu(@AuthenticationPrincipal PhienNguoiDung user,@RequestParam(defaultValue="false") boolean dongY, RedirectAttributes flash) {
        thu.tuyChon(user.getMaNguoiDung(),dongY,"ACCOUNT");
        flash.addFlashAttribute("message","Đã lưu tùy chọn nhận email.");
        return "redirect:/account/notification-preferences";
    }
    @GetMapping("/promo/unsubscribe")
    String huy() { return "notification/unsubscribe"; }
    @PostMapping("/promo/unsubscribe")
    String xacNhan(@RequestParam String token,Model model) {
        thu.huy(token);
        model.addAttribute("done",true);
        return "notification/unsubscribe";
    }
}
