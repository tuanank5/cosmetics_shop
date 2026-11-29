package com.beautyshop.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class NganSachHoanTienTest {
    @Test
    void truCaDaHoanVaDangGiuDenBienSoTienThucThu() {
        assertThat(NganSachHoanTien.conLai(tien(100), tien(70), tien(29))).isEqualByComparingTo(tien(1));
        assertThat(NganSachHoanTien.conLai(tien(100), tien(70), tien(30))).isZero();
        assertThatThrownBy(() -> NganSachHoanTien.conLai(tien(100), tien(70), tien(31)))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void chiGiuToanPhanTuNganSachDuongConNguyen() {
        assertThat(NganSachHoanTien.giuToanPhan(tien(100), tien(0), tien(0))).isEqualByComparingTo(tien(100));
        assertThatThrownBy(() -> NganSachHoanTien.giuToanPhan(tien(100), tien(0), tien(1)))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NganSachHoanTien.giuToanPhan(tien(0), tien(0), tien(0)))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tuChoiSoAmLeDongVaVuotKieuDecimal() {
        for (var tien : new String[] {"-1", "0.5", "1000000000000000"}) {
            assertThatThrownBy(() -> NganSachHoanTien.conLai(new BigDecimal(tien), tien(0), tien(0)))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    private BigDecimal tien(long soTien) { return BigDecimal.valueOf(soTien); }
}
