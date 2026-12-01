package com.beautyshop.service;

import com.beautyshop.repository.GioHang_Repository.MucGio;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BaoGiaXacNhan(UUID ma, Instant hetHan, long khach, long diaChi,
        String voucher, String ship, List<Dong> dong, List<BigDecimal> tien,
        Long maHang, Long maShip) implements Serializable {
    public record Dong(long sku, int soLuong, int khaDung, BigDecimal gia) implements Serializable {}

    public static BaoGiaXacNhan tao(long khach, long diaChi, String voucher, String ship,
            List<MucGio> muc, PhieuGiamGia_Service.BaoGia gia) {
        return new BaoGiaXacNhan(UUID.randomUUID(), Instant.now().plusSeconds(600), khach, diaChi,
            chuanHoa(voucher), chuanHoa(ship), cacDong(muc), cacKhoan(gia), gia.hang().maVoucher(), gia.ship().maVoucher());
    }

    public boolean khop(long khach, long diaChi, String voucher, String ship,
            List<MucGio> muc, PhieuGiamGia_Service.BaoGia gia) {
        return Instant.now().isBefore(hetHan) && this.khach == khach && this.diaChi == diaChi
            && this.voucher.equals(chuanHoa(voucher)) && this.ship.equals(chuanHoa(ship))
            && dong.equals(cacDong(muc)) && tien.equals(cacKhoan(gia))
            && java.util.Objects.equals(maHang, gia.hang().maVoucher())
            && java.util.Objects.equals(maShip, gia.ship().maVoucher());
    }

    private static String chuanHoa(String ma) { return ma == null ? "" : ma.strip(); }
    private static List<Dong> cacDong(List<MucGio> muc) {
        return muc.stream().map(m -> new Dong(m.maBienThe(), m.soLuong(), m.khaDung(),
            m.giaBan().stripTrailingZeros())).toList();
    }
    private static List<BigDecimal> cacKhoan(PhieuGiamGia_Service.BaoGia gia) {
        return List.of(gia.phiChuan(), gia.hang().soTien(), gia.ship().soTien(), gia.tong())
            .stream().map(BigDecimal::stripTrailingZeros).toList();
    }
}
