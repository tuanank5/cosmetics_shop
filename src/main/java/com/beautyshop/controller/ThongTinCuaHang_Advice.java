package com.beautyshop.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class ThongTinCuaHang_Advice {
    private final boolean daDuyet;
    private final boolean xemTruoc;

    public ThongTinCuaHang_Advice(Environment env,
            @Value("${app.shop.policies-approved:false}") boolean daDuyet,
            @Value("${app.shop.preview-enabled:false}") boolean xemTruoc) {
        this.daDuyet = daDuyet;
        this.xemTruoc = xemTruoc && env.acceptsProfiles(Profiles.of("(dev | test) & !prod"));
    }

    @ModelAttribute("uiShopPreview")
    public boolean hienLienKet() { return daDuyet || xemTruoc; }

    @ModelAttribute("uiShopApproved")
    public boolean daDuyet() { return daDuyet; }
}
