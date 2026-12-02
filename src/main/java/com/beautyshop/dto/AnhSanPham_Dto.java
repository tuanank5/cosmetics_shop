package com.beautyshop.dto;

import com.beautyshop.model.AnhSanPham;

public record AnhSanPham_Dto(String url, boolean anhChinh) {
    public static AnhSanPham_Dto tu(AnhSanPham anh) {
        return new AnhSanPham_Dto(anh.getUrlHinhAnh(), anh.isAnhChinh());
    }
}
