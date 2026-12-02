package com.beautyshop.controller.admin;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AdminNhapCatalogCsvTest {
    @Test
    void chanCongThucNgayCaKhiCoKhoangTrangVaKyTuUnicode() {
        for (String value : new String[] {"=1+1", " \u00a0+1", "\t-2", "@SUM(1)", "\uFEFF＝1", "\nVăn bản"}) {
            assertThat(AdminNhapCatalog_Controller.anToan(value)).isEqualTo("'" + value);
        }
        assertThat(AdminNhapCatalog_Controller.anToan("Son hồng đất")).isEqualTo("Son hồng đất");
    }
}
