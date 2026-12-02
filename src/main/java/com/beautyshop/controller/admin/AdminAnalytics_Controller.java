package com.beautyshop.controller.admin;

import com.beautyshop.analytics.Analytics_Service;
import com.beautyshop.dto.BoLocThongKe_Form;
import com.beautyshop.service.ThongKe_Service;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
class AdminAnalytics_Controller {
    private final Analytics_Service analytics;
    private final ThongKe_Service thongKe;

    AdminAnalytics_Controller(Analytics_Service analytics, ThongKe_Service thongKe) {
        this.analytics = analytics;
        this.thongKe = thongKe;
    }

    @GetMapping("/admin/analytics")
    String baoCao(@ModelAttribute("boLoc") BoLocThongKe_Form boLoc, BindingResult errors, Model model) {
        var ky = thongKe.xacDinhKy(boLoc, errors);
        model.addAttribute("ky", ky);
        model.addAttribute("homNay", thongKe.homNay());
        try {
            model.addAttribute("baoCao", analytics.baoCao(ky));
        } catch (DataAccessException | TransactionException loi) {
            model.addAttribute("analyticsUnavailable", true);
        }
        return "admin/analytics";
    }
}
