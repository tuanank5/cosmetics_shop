package com.beautyshop.config;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

class GioVietNamTest {
    private final GioVietNam gio = new GioVietNam();

    @ParameterizedTest
    @CsvSource({
        "2026-12-02T21:29:55,03/12/2026 04:29:55",
        "2026-11-30T20:15:00,01/12/2026 03:15:00",
        "2026-12-31T17:00:00,01/01/2027 00:00:00"
    })
    void cungMotThoiDiem(String utc, String expected) {
        assertThat(gio.utc(LocalDateTime.parse(utc))).isEqualTo(expected);
        Instant instant = Instant.parse(utc + "Z");
        assertThat(gio.hienThi(instant)).isEqualTo(expected);
        var vietnam = instant.atOffset(java.time.ZoneOffset.ofHours(7));
        assertThat(gio.hienThi(vietnam)).isEqualTo(expected);
        assertThat(gio.hienThi(vietnam.toLocalDateTime())).isEqualTo(expected);
    }

    @Test void giuNguyenGioKhongRoNguonVaNgayLich() {
        assertThat(gio.hienThi(LocalDateTime.parse("2026-12-03T04:29:55"))).isEqualTo("03/12/2026 04:29:55");
        assertThat(gio.hienThi(LocalDate.parse("2026-12-31"))).isEqualTo("31/12/2026");
        assertThat(gio.cotUtc("legacy")).isEqualTo("legacy");
        assertThat(gio.hienThi(null)).isNull();
        assertThat(gio.utc(null)).isNull();
        assertThat(gio.cotUtc(null)).isNull();
    }
}
