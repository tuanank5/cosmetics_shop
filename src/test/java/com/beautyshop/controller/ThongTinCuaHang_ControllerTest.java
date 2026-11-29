package com.beautyshop.controller;

import com.beautyshop.service.HoiDapCuaHang_Service;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ThongTinCuaHang_ControllerTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
        .withUserConfiguration(ThongTinCuaHang_Advice.class, ThongTinCuaHang_Controller.class)
        .withBean(HoiDapCuaHang_Service.class, () -> mock(HoiDapCuaHang_Service.class));

    @Test
    void macDinhTatCaTrangVaLinkXemTruoc() {
        context.withPropertyValues("spring.profiles.active=dev").run(app ->
            assertThat(app).doesNotHaveBean(ThongTinCuaHang_Controller.class)
                .doesNotHaveBean(ThongTinCuaHang_Advice.class));
    }

    @Test
    void productionTatKeCaKhiBatCoVaKemProfileDev() {
        context.withPropertyValues("spring.profiles.active=prod,dev", "app.shop.preview-enabled=true").run(app ->
            assertThat(app).doesNotHaveBean(ThongTinCuaHang_Controller.class)
                .doesNotHaveBean(ThongTinCuaHang_Advice.class));
    }

    @Test
    void coXemTruocMoDongThoiTrangVaLinkTrenDev() {
        context.withPropertyValues("spring.profiles.active=dev", "app.shop.preview-enabled=true").run(app ->
            assertThat(app).hasSingleBean(ThongTinCuaHang_Controller.class)
                .hasSingleBean(ThongTinCuaHang_Advice.class));
    }
}
