package com.beautyshop.controller.admin;

import com.beautyshop.service.TuVan_Service;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ai")
class AdminTuVan_Controller {
    private final TuVan_Service tuVanService;

    private final java.util.Optional<com.beautyshop.service.DonLichSuTuVan_Job> cleanup;
    AdminTuVan_Controller(TuVan_Service tuVanService, java.util.Optional<com.beautyshop.service.DonLichSuTuVan_Job> cleanup) {
        this.tuVanService = tuVanService;
        this.cleanup = cleanup;
    }

    @GetMapping
    String trangThai(Model model) {
        model.addAttribute("trangThai", tuVanService.trangThai());
        cleanup.ifPresent(job -> model.addAttribute("historyStats",job.stats()));
        return "admin/chat/index";
    }

    @PostMapping("/reindex")
    String napLai(RedirectAttributes flash) {
        try {
            tuVanService.napLai();
            flash.addFlashAttribute("message", "Đã làm mới nguồn thông tin tư vấn.");
        } catch (IllegalStateException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/ai";
    }

    @PostMapping("/faq/reindex")
    String napFaq(RedirectAttributes flash) {
        try {
            tuVanService.napFaq();
            flash.addFlashAttribute("message","Đã đồng bộ chỉ mục FAQ.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error","Chưa đồng bộ được FAQ. Kiểm tra cấu hình và thử lại.");
        }
        return "redirect:/admin/ai";
    }
}
