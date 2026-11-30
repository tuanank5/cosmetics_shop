package com.beautyshop.dto;

public record MucCatalogAdmin(Long ma, String maHienThi, String ten, String duongDan, boolean dangHoatDong,
                              String danhMuc, String thuongHieu, long soBienThe, String urlHinhAnh) {
    public MucCatalogAdmin(Long ma, String maHienThi, String ten, String duongDan, boolean dangHoatDong) {
        this(ma, maHienThi, ten, duongDan, dangHoatDong, null, null, 0, null);
    }
}
