package com.beautyshop.controller;

import com.beautyshop.dto.PhanTrang;
import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.ThongBaoKhuyenMai_Service;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/account/notifications")
class ThongBaoKhuyenMai_Controller {
    private final ThongBaoKhuyenMai_Service thongBao;

    ThongBaoKhuyenMai_Controller(ThongBaoKhuyenMai_Service thongBao) { this.thongBao = thongBao; }

    @GetMapping
    String hopThu(@AuthenticationPrincipal PhienNguoiDung phien, @RequestParam(defaultValue = "0") int page, Model model) {
        var trang = thongBao.hopThu(phien, PhanTrang.yeuCau(page, 20));
        model.addAttribute("cacThongBao", trang.getContent());
        model.addAttribute("pager", PhanTrang.tu(trang, p -> "/account/notifications?page=" + p));
        return "notification/inbox";
    }

    @GetMapping("/{ma}")
    String chiTiet(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID ma, Model model) {
        model.addAttribute("thongBao", thongBao.doc(phien, ma));
        return "notification/detail";
    }

    @PostMapping("/{ma}/read")
    String daDoc(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID ma) {
        thongBao.danhDauDoc(phien, ma);
        return "redirect:/account/notifications/" + ma;
    }

    @GetMapping("/{ma}/open")
    String mo(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID ma) {
        String dich = ThongBaoKhuyenMai_Service.duongDan(thongBao.doc(phien, ma).duongDan());
        if (dich.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return "redirect:" + dich;
    }
}
