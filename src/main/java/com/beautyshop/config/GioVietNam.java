package com.beautyshop.config;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;

/** Format view values. Only utc() interprets an unzoned date-time as UTC. */
public final class GioVietNam {
    private static final ZoneId VIET_NAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String hienThi(TemporalAccessor value) {
        return switch (value) {
            case null -> null;
            case Instant instant -> NGAY_GIO.format(instant.atZone(VIET_NAM));
            case OffsetDateTime offset -> NGAY_GIO.format(offset.atZoneSameInstant(VIET_NAM));
            case LocalDate date -> NGAY.format(date);
            case LocalDateTime wallTime -> NGAY_GIO.format(wallTime);
            default -> throw new IllegalArgumentException("Unsupported display time: " + value.getClass());
        };
    }

    /** For columns whose writers and historical fixture contract explicitly use UTC. */
    public String utc(LocalDateTime value) {
        return value == null ? null : hienThi(value.toInstant(ZoneOffset.UTC));
    }

    /** JdbcClient listOfRows returns JDBC values for the map-backed admin views. */
    public String cotUtc(Object value) {
        return switch (value) {
            case null -> null;
            case Timestamp timestamp -> utc(timestamp.toLocalDateTime());
            case LocalDateTime wallTime -> utc(wallTime);
            case Instant instant -> hienThi(instant);
            case OffsetDateTime offset -> hienThi(offset);
            default -> value.toString();
        };
    }
}
