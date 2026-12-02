package com.beautyshop.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class NhapCatalog_Dto {
    private NhapCatalog_Dto() {}

    public record SanPhamNhap(int dong, String ref, String ten, String slug, Long danhMuc, Long thuongHieu,
                              String moTa, String thanhPhan, String cachDung, String loaiDa, boolean hoatDong) {
        public DanhMucSanPhamThuongHieu_Form form() {
            var form = new DanhMucSanPhamThuongHieu_Form();
            form.setName(ten);
            form.setSlug(slug);
            form.setCategoryId(danhMuc);
            form.setBrandId(thuongHieu);
            form.setDescription(moTa);
            form.setIngredients(thanhPhan);
            form.setUsageGuide(cachDung);
            form.setSkinTypeTags(loaiDa);
            form.setActive(hoatDong);
            return form;
        }
    }

    public record BienTheNhap(int dong, String ref, String refSanPham, String ten, BigDecimal gia, Integer ton,
                               boolean hoatDong) {
        public BienTheSanPham_Form form() {
            var form = new BienTheSanPham_Form();
            form.setTenBienThe(ten);
            form.setGiaBan(gia);
            form.setSoLuongTrongKho(ton);
            form.setDangHoatDong(hoatDong);
            return form;
        }
    }

    public record DongBaoCao(String sheet, int dong, String ref, String truoc, String sau,
                             String trangThai, String thongBao) {
        public DongBaoCao ketQua(String trangThai, String thongBao, String sau) {
            return new DongBaoCao(sheet, dong, ref, truoc, sau, trangThai, thongBao);
        }
    }

    public record BanNhap(UUID id, long admin, Instant hetHan, String bam, List<SanPhamNhap> sanPham,
                          List<BienTheNhap> bienThe, List<DongBaoCao> baoCao, boolean daNhap, UUID bienNhan) {
        public BanNhap {
            sanPham = List.copyOf(sanPham);
            bienThe = List.copyOf(bienThe);
            baoCao = List.copyOf(baoCao);
        }

        public boolean hopLe() {
            return !daNhap && !sanPham.isEmpty() && baoCao.stream().allMatch(dong -> "Hợp lệ".equals(dong.trangThai()));
        }
    }

    public record KetQua(UUID id, long admin, int soSanPham, int soBienThe, List<DongBaoCao> baoCao) {
        public KetQua { baoCao = List.copyOf(baoCao); }
    }
}
