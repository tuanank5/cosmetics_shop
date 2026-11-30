package com.beautyshop.controller.admin;

import com.beautyshop.backup.QuanLySaoLuu_Service;
import com.beautyshop.security.PhienNguoiDung;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

@Controller
@RequestMapping("/admin/backups")
public class AdminSaoLuu_Controller {
    private final QuanLySaoLuu_Service backups;
    public AdminSaoLuu_Controller(QuanLySaoLuu_Service backups) { this.backups=backups; }
    @GetMapping
    String trang(@AuthenticationPrincipal PhienNguoiDung user,Model model) {
        model.addAttribute("allowed",backups.duocPhep(user) && backups.sanSang());
        model.addAttribute("jobs",backups.danhSach());
        model.addAttribute("log",backups.nhatKy());
        return "admin/backups";
    }
    @PostMapping
    String tao(@AuthenticationPrincipal PhienNguoiDung user, RedirectAttributes flash) {
        try { backups.tao(user); flash.addFlashAttribute("message","Đã xếp hàng sao lưu."); }
        catch (IllegalStateException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/admin/backups";
    }
    @PostMapping("/{id}/verify")
    String kiemTra(@AuthenticationPrincipal PhienNguoiDung user,@PathVariable UUID id,RedirectAttributes flash) {
        try { backups.kiemTraTep(user,id); flash.addFlashAttribute("message","SHA-256 khớp bản ghi tạo archive."); }
        catch (IllegalStateException ex) { flash.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/admin/backups";
    }
}
