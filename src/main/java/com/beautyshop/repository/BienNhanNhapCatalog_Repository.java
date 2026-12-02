package com.beautyshop.repository;

import com.beautyshop.dto.NhapCatalog_Dto.KetQua;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class BienNhanNhapCatalog_Repository {
    private final JdbcClient jdbc;
    private final ObjectMapper mapper;

    public BienNhanNhapCatalog_Repository(JdbcClient jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public record BienNhan(long ma, UUID id, long admin, String json) {}

    public Optional<BienNhan> theoBam(String bam) {
        return jdbc.sql("""
            SELECT ma_bien_nhan, ma_yeu_cau, ma_nguoi_thuc_hien, bao_cao FROM bien_nhan_nhap_catalog
            WHERE bam_tap_tin = ?
            """).param(bam).query((rs, row) -> new BienNhan(rs.getLong(1), UUID.fromString(rs.getString(2)),
                rs.getLong(3), rs.getString(4))).optional();
    }

    public Optional<KetQua> cuaAdmin(UUID id, long admin) {
        return jdbc.sql("SELECT bao_cao FROM bien_nhan_nhap_catalog WHERE ma_yeu_cau = ? AND ma_nguoi_thuc_hien = ?")
            .params(id.toString(), admin).query(String.class).optional().map(this::ketQua);
    }

    public long datCho(UUID id, String bam, long admin) {
        jdbc.sql("""
            INSERT INTO bien_nhan_nhap_catalog(ma_yeu_cau, bam_tap_tin, ma_nguoi_thuc_hien, thoi_gian, bao_cao)
            VALUES (?, ?, ?, UTC_TIMESTAMP(6), '{}')
            """).params(id.toString(), bam, admin).update();
        return theoBam(bam).orElseThrow().ma();
    }

    public void hoanTat(long ma, KetQua ketQua) {
        try {
            jdbc.sql("UPDATE bien_nhan_nhap_catalog SET bao_cao = ? WHERE ma_bien_nhan = ?")
                .params(mapper.writeValueAsString(ketQua), ma).update();
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Không thể lưu biên nhận import.", exception);
        }
    }

    public KetQua ketQua(BienNhan bienNhan) {
        return ketQua(bienNhan.json());
    }

    private KetQua ketQua(String json) {
        try {
            return mapper.readValue(json, KetQua.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Không thể đọc biên nhận import.", exception);
        }
    }
}
