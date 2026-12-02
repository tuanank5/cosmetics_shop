package com.beautyshop.controller.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.beautyshop.analytics.Analytics_Service;
import com.beautyshop.dto.BoLocThongKe_Form;
import com.beautyshop.service.ThongKe_Service;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

class AdminAnalyticsTest {
    @Test
    void baoCaoHienLoiKhiKhoPhanTichKhongSanSang() {
        var analytics = mock(Analytics_Service.class);
        var thongKe = mock(ThongKe_Service.class);
        var form = new BoLocThongKe_Form();
        var errors = new BeanPropertyBindingResult(form, "boLoc");
        var ngay = LocalDate.of(2026, 12, 3);
        var ky = new ThongKe_Service.Ky(ngay, ngay, null);
        when(thongKe.xacDinhKy(form, errors)).thenReturn(ky);
        when(thongKe.homNay()).thenReturn(ngay);
        when(analytics.baoCao(ky)).thenThrow(new DataAccessResourceFailureException("fixture"));

        var model = new ExtendedModelMap();
        assertThat(new AdminAnalytics_Controller(analytics, thongKe).baoCao(form, errors, model)).isEqualTo("admin/analytics");
        assertThat(model.asMap()).containsEntry("analyticsUnavailable", true).doesNotContainKey("baoCao");
    }
}
