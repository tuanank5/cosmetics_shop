package com.beautyshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ThongBaoKhuyenMai_Form(
    @NotBlank @Size(max = 120) String tieuDe,
    @NotBlank @Size(max = 2000) String noiDung,
    @Size(max = 160) String duongDan,
    @NotNull Kieu kieuNguoiNhan,
    @Size(max = 6000) String danhSachMa,
    Kenh kenh, @Size(max=40) String loai, Long maPhieu, Boolean locXacMinh, Boolean locDongY, java.time.LocalDateTime hieuLucTu, java.time.LocalDateTime hieuLucDen
) {
    public ThongBaoKhuyenMai_Form {
        locXacMinh=Boolean.TRUE.equals(locXacMinh);
        locDongY=Boolean.TRUE.equals(locDongY);
        if (kenh==null) kenh=Kenh.WEB;
    }
    public ThongBaoKhuyenMai_Form(String tieuDe, String noiDung, String duongDan, Kieu kieu, String ds) {
        this(tieuDe,noiDung,duongDan,kieu,ds,Kenh.WEB,"Khuyến mãi",null,false,false,null,null);
    }
    public enum Kenh { WEB, EMAIL, BOTH }
    public enum Kieu { ALL_ACTIVE, SELECTED }
}
