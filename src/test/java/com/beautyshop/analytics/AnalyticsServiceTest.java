package com.beautyshop.analytics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.beautyshop.analytics.Analytics_Adapter.Loai;
import com.beautyshop.analytics.Analytics_Adapter.TinHieu;
import com.beautyshop.analytics.Analytics_Adapter.Tuyen;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AnalyticsServiceTest {
    private final Analytics_Repository repository = mock(Analytics_Repository.class);
    private final LocalDateTime now = LocalDateTime.parse("2026-12-03T02:00:00");
    private final Analytics_Service service = new Analytics_Service(repository,
        Clock.fixed(Instant.parse("2026-12-03T02:00:00Z"), ZoneOffset.UTC));

    @Test
    void hangDoiGioiHanVaChiGhiMotLoNho() {
        UUID token = UUID.randomUUID();
        var tin = new TinHieu(Loai.page_view, Tuyen.home);
        for (int i = 0; i < Analytics_Service.SUC_CHUA; i++) assertThat(service.xepHang(token, tin)).isTrue();
        assertThat(service.xepHang(token, tin)).isFalse();
        verifyNoInteractions(repository);

        service.ghiLo();
        verify(repository).ghiNhom(eq(Analytics_Service.bam(token)), anyString(), argThat(rows -> rows.size() == 128), eq(now));
        assertThat(service.xepHang(token, tin)).isTrue();
    }

    @Test
    void chiLuuBamCuaLuaChonVaDungMocUtc() {
        UUID token = service.taoDongY();
        assertThat(token.version()).isEqualTo(4);
        verify(repository).taoDongY(Analytics_Service.bam(token), now, now.plusDays(30));
        service.rutDongY(token);
        verify(repository).rutDongY(Analytics_Service.bam(token));
        service.donHetHan();
        verify(repository).donHetHan(now, now.minusDays(30));
    }
}
