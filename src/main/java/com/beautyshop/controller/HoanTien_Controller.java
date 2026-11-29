package com.beautyshop.controller;

import com.beautyshop.service.HoanTien_Service;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
class HoanTien_Controller {
    private final HoanTien_Service hoanTien;

    HoanTien_Controller(HoanTien_Service hoanTien) {
        this.hoanTien = hoanTien;
    }

    @GetMapping("/orders/{id}/refunds")
    String xem(@PathVariable long id, Model model) {
        model.addAttribute("trang", hoanTien.xemCustomer(id));
        model.addAttribute("quanTri", false);
        model.addAttribute("maDon", id);
        return "order/refunds";
    }
}
