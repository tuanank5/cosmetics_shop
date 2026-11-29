package com.beautyshop.controller;

import com.beautyshop.service.HoiDapCuaHang_Service;
import com.beautyshop.service.HoiDapCuaHang_Service.ChuDe;
import com.beautyshop.shipping.ShippingFee_Policy;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/shop")
@Profile("(dev | test) & !prod")
@ConditionalOnProperty(name = "app.shop.preview-enabled", havingValue = "true")
public class ThongTinCuaHang_Controller {
    private static final int MAX_TU_KHOA = 160;
    private static final Map<String, String> TRANG = Map.of(
        "about", "Giới thiệu",
        "contact", "Liên hệ",
        "buying", "Hướng dẫn mua hàng",
        "payment", "Thanh toán",
        "shipping", "Vận chuyển",
        "returns", "Đổi trả",
        "privacy", "Bảo mật",
        "terms", "Điều khoản"
    );

    private final HoiDapCuaHang_Service hoiDap;

    public ThongTinCuaHang_Controller(HoiDapCuaHang_Service hoiDap) {
        this.hoiDap = hoiDap;
    }

    @ModelAttribute
    public void gioiHanBanXemTruoc(HttpServletResponse response) {
        response.setHeader("X-Robots-Tag", "noindex, nofollow");
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    @GetMapping("/{trang}")
    public String docTrang(@PathVariable String trang, Model model) {
        String tieuDe = TRANG.get(trang);
        if (tieuDe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("trang", trang);
        model.addAttribute("tieuDe", tieuDe);
        model.addAttribute("phiGiaoHang", ShippingFee_Policy.STANDARD_FEE);
        model.addAttribute("nguongMienPhi", ShippingFee_Policy.FREE_SHIPPING_THRESHOLD);
        return "shop/info";
    }

    @GetMapping("/faq")
    public String faq(@RequestParam(name = "q", defaultValue = "") String tuKhoa,
                      @RequestParam(name = "topic", required = false) ChuDe chuDe, Model model) {
        if (tuKhoa.length() > MAX_TU_KHOA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("gioiHanTuKhoa", MAX_TU_KHOA);
        model.addAttribute("chuDe", chuDe);
        model.addAttribute("cacChuDe", ChuDe.values());
        model.addAttribute("cacNhom", hoiDap.tim(tuKhoa, chuDe));
        return "shop/faq";
    }
}
