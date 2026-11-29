package com.beautyshop.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import com.beautyshop.repository.DonHang_Repository;
import com.beautyshop.repository.HoanTien_Repository;
import com.beautyshop.security.PhienNguoiDung;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

class HoanTienGateTest {
    @Test
    void khiTatXacMinhKhongDocNguonChungTuVaKhongGhiLedger() {
        var repo = mock(HoanTien_Repository.class);
        var don = mock(DonHang_Repository.class);
        var audit = mock(NhatKyQuanTri_Service.class);
        var service = new HoanTien_Service(repo, don, mock(QuyenDonHang_Service.class), audit, false);
        var admin = mock(PhienNguoiDung.class);
        when(admin.getMaNguoiDung()).thenReturn(8L);
        when(admin.getPhienBanXacThuc()).thenReturn(2L);
        when(repo.adminConHieuLuc(8, 2)).thenReturn(true);
        var truoc = SecurityContextHolder.getContext();
        var phien = SecurityContextHolder.createEmptyContext();
        phien.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(admin, null,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        SecurityContextHolder.setContext(phien);
        try {
            assertThatThrownBy(() -> service.xacMinhCod(1, UUID.randomUUID()))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Xác minh thực chi COD đang tắt.");
        } finally {
            SecurityContextHolder.setContext(truoc);
        }
        verify(repo).adminConHieuLuc(8, 2);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(audit, don);
    }
}
