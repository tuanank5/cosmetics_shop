package com.beautyshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ThongBaoKhuyenMai_Form(
    @NotBlank @Size(max = 120) String tieuDe,
    @NotBlank @Size(max = 2000) String noiDung,
    @Size(max = 160) String duongDan,
    @NotNull Kieu kieuNguoiNhan,
    @Size(max = 6000) String danhSachMa
) {
    public enum Kieu { ALL_ACTIVE, SELECTED }
}
