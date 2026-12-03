package com.beautyshop.service;

import com.beautyshop.order.OrderStatus;
import com.beautyshop.payment.Momo_Settings;
import com.beautyshop.repository.DiaChiNguoiDung_Repository;
import com.beautyshop.repository.DonHang_Repository;
import com.beautyshop.repository.DonHang_Repository.Don;
import com.beautyshop.repository.GioHang_Repository;
import com.beautyshop.repository.ThanhToanMomo_Repository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class DonHangTransitionsTest {
    private static final long MA_DON = 40L;
    private final DonHang_Repository repository = mock(DonHang_Repository.class);
    private final QuyenDonHang_Service quyen = mock(QuyenDonHang_Service.class);
    private final TonKho_Service kho = mock(TonKho_Service.class);
    private final PhieuGiamGia_Service voucher = mock(PhieuGiamGia_Service.class);
    private final SuKienQuanTri_Service audit = mock(SuKienQuanTri_Service.class);
    private final DonHang_Service service = new DonHang_Service(repository, mock(GioHang_Repository.class),
        mock(DiaChiNguoiDung_Repository.class), kho, voucher, quyen, mock(ThanhToanMomo_Repository.class),
        mock(Momo_Settings.class), audit);

    @Test
    void donKhongThuocKhachBiChanTruocKhiDocHoacGhiDon() {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND)).when(quyen).kiemTraSoHuu(MA_DON);

        assertThatThrownBy(() -> service.huyCustomer(MA_DON))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                loi -> org.assertj.core.api.Assertions.assertThat(loi.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verifyNoInteractions(repository, kho, voucher);
    }

    @Test
    void guiLaiHuyDonCodDaHuyKhongHoanTonHoacVoucherLanHai() {
        donCod(OrderStatus.CANCELLED);

        service.huyCustomer(MA_DON);

        verify(quyen).kiemTraSoHuu(MA_DON);
        verify(repository).timDon(MA_DON, true);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(kho, voucher);
    }

    @Test
    void donDangDongGoiKhongTheHuyDuChuaThuTien() {
        donCod(OrderStatus.PACKING);
        when(repository.trangThaiThanhToanCOD(MA_DON)).thenReturn(Optional.of("UNPAID"));

        assertThatThrownBy(() -> service.huyCustomer(MA_DON))
            .isInstanceOf(IllegalStateException.class).hasMessageContaining("không thể hủy");
        verify(repository, never()).doiTrangThai(anyLong(), any());
        verifyNoInteractions(kho, voucher);
    }

    @Test
    void adminKhongTheXacNhanDonDaHuy() {
        donCod(OrderStatus.CANCELLED);

        assertThatThrownBy(() -> service.chuyenAdmin(MA_DON, OrderStatus.CONFIRMED))
            .isInstanceOf(IllegalStateException.class).hasMessageContaining("Không thể chuyển đơn");
        verify(repository).timDon(MA_DON, true);
        verifyNoMoreInteractions(repository);
        verify(audit, never()).thanhCong(any(), anyLong(), any(), any());
    }

    private void donCod(OrderStatus trangThai) {
        Don don = mock(Don.class);
        when(don.maDonHang()).thenReturn(MA_DON);
        when(don.trangThai()).thenReturn(trangThai);
        when(don.phuongThuc()).thenReturn("COD");
        when(repository.timDon(MA_DON, true)).thenReturn(Optional.of(don));
    }
}
