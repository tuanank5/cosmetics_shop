package com.beautyshop.order;

import static org.assertj.core.api.Assertions.assertThat;
import com.beautyshop.order.BaoPhuHoanTien.DongNhan;
import com.beautyshop.order.BaoPhuHoanTien.MucDaMua;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class BaoPhuHoanTienTest {
    private static final MucDaMua MUC = new MucDaMua(10, "SKU-QA", 2);
    private static final DongNhan DA_MO = new DongNhan(20, 10, 1, 0, 1, 0, 0);
    private static final DongNhan HONG = new DongNhan(21, 10, 1, 0, 0, 1, 0);
    private static final BigDecimal THUC_THU = BigDecimal.valueOf(115_000);
    private static final BigDecimal PHI = BigDecimal.valueOf(15_000);

    @Test
    void duHangTraTheoHaiDotBaoGomPhiDaTra() {
        var ketQua = BaoPhuHoanTien.tinh(List.of(MUC), List.of(DA_MO, HONG), THUC_THU, PHI, true);
        assertThat(ketQua.soTienHoan()).isEqualByComparingTo(THUC_THU);
        assertThat(ketQua.tienHang()).isEqualByComparingTo("100000");
        assertThat(ketQua.phiGiao()).isEqualByComparingTo(PHI);
        assertThat(ketQua.mock()).isTrue();
    }

    @Test
    void cachLyKhacVaMucChuaNhanKhongChoRaSoTien() {
        var cachLy = new DongNhan(21, 10, 1, 0, 0, 0, 1);
        assertThat(BaoPhuHoanTien.tinh(List.of(MUC), List.of(DA_MO, cachLy), THUC_THU, PHI, false).soTienHoan()).isNull();
        var conThieu = BaoPhuHoanTien.tinh(List.of(MUC, new MucDaMua(11, "SKU-KHAC", 1)),
            List.of(DA_MO, HONG), THUC_THU, PHI, false);
        assertThat(conThieu.cacMuc()).last().isEqualTo(new BaoPhuHoanTien.BaoPhu("SKU-KHAC", 1, 0));
        assertThat(conThieu.soTienHoan()).isNull();
    }

    @Test
    void duHangVanCanThanhToanKhopVaKhongDemLapDongNhan() {
        assertThat(BaoPhuHoanTien.tinh(List.of(MUC), List.of(DA_MO, HONG), null, PHI, false).soTienHoan()).isNull();
        assertThat(BaoPhuHoanTien.tinh(List.of(MUC), List.of(DA_MO, HONG), THUC_THU, THUC_THU.add(PHI), false)
            .soTienHoan()).isNull();
        var trung = BaoPhuHoanTien.tinh(List.of(MUC), List.of(DA_MO, DA_MO), THUC_THU, PHI, false);
        assertThat(trung.cacMuc()).isEmpty();
        assertThat(trung.thongBao()).contains("kiểm định lệch");
        var vuot = BaoPhuHoanTien.tinh(List.of(MUC), List.of(DA_MO, HONG, new DongNhan(22, 10, 1, 1, 0, 0, 0)),
            THUC_THU, PHI, false);
        assertThat(vuot.soTienHoan()).isNull();
    }
}
