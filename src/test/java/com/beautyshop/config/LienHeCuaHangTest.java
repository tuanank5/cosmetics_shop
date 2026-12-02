package com.beautyshop.config;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class LienHeCuaHangTest {
    @Test
    void hienThiCacKenhDuocCauHinhHopLe() {
        var lienHe = new LienHeCuaHang(" +84 000 000 000 ", " contact@example.invalid ",
            "https://zalo.me/fixture", "https://www.facebook.com/fixture", "https://instagram.com/fixture/");
        assertThat(lienHe.goiDien()).isEqualTo("tel:+84000000000");
        assertThat(lienHe.guiEmail()).isEqualTo("mailto:contact@example.invalid");
        assertThat(lienHe.zalo()).isEqualTo("https://zalo.me/fixture");
        assertThat(lienHe.facebook()).isEqualTo("https://www.facebook.com/fixture");
        assertThat(lienHe.instagram()).isEqualTo("https://instagram.com/fixture/");
    }

    @Test
    void anKenhTrongSaiGiaoThucVaTrangMangXaHoiChung() {
        var lienHe = new LienHeCuaHang(" ", "example@invalid?subject=hidden", "http://zalo.me/fixture",
            "https://facebook.com.evil.invalid/fixture", "https://www.instagram.com/?ignored=true");
        assertThat(lienHe.goiDien()).isNull();
        assertThat(lienHe.guiEmail()).isNull();
        assertThat(lienHe.zalo()).isNull();
        assertThat(lienHe.facebook()).isNull();
        assertThat(lienHe.instagram()).isNull();
    }
    @Test
    void chiChapNhanLienKetDiaDiemGoogleMapsQuaHttps() {
        for (String url : java.util.List.of("https://maps.app.goo.gl/Fixture123",
                "https://www.google.com/maps/dir/?api=1&destination=fixture",
                "https://www.google.com/maps/place/fixture")) {
            assertThat(banDo(url)).isEqualTo(url);
        }
        for (String url : java.util.List.of("", "javascript:void(0)", "http://maps.app.goo.gl/fixture",
                "https://www.google.com/url?q=fixture", "https://www.google.com/maps/",
                "https://google.com.evil.invalid/maps/place/fixture",
                "https://user@maps.app.goo.gl/fixture", "https://maps.app.goo.gl:8000/fixture")) {
            assertThat(banDo(url)).isNull();
        }
    }

    private String banDo(String url) {
        return new LienHeCuaHang("", "", "", "", "", "", "", url).googleMaps();
    }
}
