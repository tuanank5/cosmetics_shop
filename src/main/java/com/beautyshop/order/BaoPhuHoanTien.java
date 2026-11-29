package com.beautyshop.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class BaoPhuHoanTien {
    private BaoPhuHoanTien() {}

    public record MucDaMua(long maChiTietDonHang, String skuKhiDat, int soLuong) {}
    public record DongNhan(long maDongNhan, long maChiTietDonHang, int thucNhan,
                           int duBan, int daMo, int hong, int cachLyKhac) {
        long daDoiChieu() { return (long) duBan + daMo + hong; }
        boolean hopLe() { return thucNhan > 0 && daDoiChieu() + cachLyKhac == thucNhan; }
    }

    public record BaoPhu(String sku, int daMua, long daDoiChieu) {}
    public record KetQua(List<BaoPhu> cacMuc, String thongBao, BigDecimal soTienHoan,
                         BigDecimal tienHang, BigDecimal phiGiao, boolean mock) {}

    public static KetQua tinh(List<MucDaMua> cacMuc, List<DongNhan> daNhan, BigDecimal daThu,
                              BigDecimal phiGiao, boolean mock) {
        Map<Long, MucDaMua> theoMa = cacMuc.stream()
            .collect(Collectors.toMap(MucDaMua::maChiTietDonHang, Function.identity()));
        var theoDongNhan = daNhan.stream().map(DongNhan::maDongNhan).distinct().count();
        var theoMuc = daNhan.stream().collect(Collectors.groupingBy(DongNhan::maChiTietDonHang));
        if (!theoMa.keySet().containsAll(theoMuc.keySet()) || theoDongNhan != daNhan.size()
            || daNhan.stream().anyMatch(dong -> !dong.hopLe())
            || theoMuc.entrySet().stream().anyMatch(muc ->
                muc.getValue().stream().mapToLong(DongNhan::thucNhan).sum() > theoMa.get(muc.getKey()).soLuong())) {
            return new KetQua(List.of(), "Dữ liệu kiểm định lệch. Cần đối chiếu hồ sơ.", null, null, null, mock);
        }
        var baoPhu = cacMuc.stream().map(muc -> new BaoPhu(muc.skuKhiDat(), muc.soLuong(),
            theoMuc.getOrDefault(muc.maChiTietDonHang(), List.of()).stream().mapToLong(DongNhan::daDoiChieu).sum())).toList();
        if (baoPhu.isEmpty() || baoPhu.stream().anyMatch(muc -> muc.daDoiChieu() != muc.daMua())) {
            return new KetQua(baoPhu, "Chưa đủ bao phủ. Chuyển đổi hàng hoặc hỗ trợ.", null, null, null, mock);
        }
        if (daThu == null || daThu.signum() <= 0 || phiGiao.signum() < 0 || phiGiao.compareTo(daThu) > 0) {
            return new KetQua(baoPhu, "Đủ bao phủ hàng trả. Cần đối chiếu lần thanh toán gốc.", null, null, null, mock);
        }
        return new KetQua(baoPhu, "Đủ điều kiện hoàn toàn phần.", daThu, daThu.subtract(phiGiao), phiGiao, mock);
    }
}
