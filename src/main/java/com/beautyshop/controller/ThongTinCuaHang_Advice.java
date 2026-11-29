package com.beautyshop.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@Profile("(dev | test) & !prod")
@ConditionalOnProperty(name = "app.shop.preview-enabled", havingValue = "true")
public class ThongTinCuaHang_Advice {
    @ModelAttribute("uiShopPreview")
    public boolean hienLienKet() {
        return true;
    }
}
