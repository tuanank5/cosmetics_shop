package com.beautyshop.config;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class GioVietNam {
    public static final ZoneId MUI_GIO = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter HIEN_THI = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        .withZone(MUI_GIO);

    private GioVietNam() {}

    public static LocalDateTime bayGio() {
        return LocalDateTime.now(MUI_GIO);
    }

    public static String hienThi(Instant thoiDiem) {
        return thoiDiem == null ? null : HIEN_THI.format(thoiDiem);
    }
}
