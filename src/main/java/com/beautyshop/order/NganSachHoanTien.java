package com.beautyshop.order;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class NganSachHoanTien {
    private NganSachHoanTien() {}

    public static BigDecimal conLai(BigDecimal thucThu, BigDecimal daHoan, BigDecimal dangGiu) {
        BigDecimal conLai = soTien(thucThu).subtract(soTien(daHoan)).subtract(soTien(dangGiu));
        if (conLai.signum() < 0) {
            throw new IllegalArgumentException("Tổng nghĩa vụ vượt số tiền thực thu.");
        }
        return conLai;
    }

    public static BigDecimal giuToanPhan(BigDecimal thucThu, BigDecimal daHoan, BigDecimal dangGiu) {
        BigDecimal conLai = conLai(thucThu, daHoan, dangGiu);
        if (conLai.signum() == 0 || conLai.compareTo(thucThu) != 0) {
            throw new IllegalArgumentException("Không còn đủ ngân sách hoàn toàn phần.");
        }
        return conLai;
    }

    private static BigDecimal soTien(BigDecimal tien) {
        if (tien.signum() < 0 || tien.compareTo(new BigDecimal("999999999999999")) > 0
            || tien.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Số tiền VND ngoài giới hạn.");
        }
        return tien.setScale(0, RoundingMode.UNNECESSARY);
    }
}
