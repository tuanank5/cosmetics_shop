package com.beautyshop.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class HoTroChungServiceTest {
    @Test
    void chiChapNhanNoiDungCoChuVaTrongGioiHan() {
        assertThat(HoTroChung_Service.noiDungHopLe("Mỹ phẩm 🌿\nCảm ơn Admin")).isTrue();
        assertThat(HoTroChung_Service.noiDungHopLe("a".repeat(1000))).isTrue();
        assertThat(HoTroChung_Service.noiDungHopLe("a".repeat(1001))).isFalse();
        assertThat(HoTroChung_Service.noiDungHopLe(" \t\r\n")).isFalse();
        assertThat(HoTroChung_Service.noiDungHopLe("abc\u0000")).isFalse();
        assertThat(HoTroChung_Service.noiDungHopLe(null)).isFalse();
    }
}
