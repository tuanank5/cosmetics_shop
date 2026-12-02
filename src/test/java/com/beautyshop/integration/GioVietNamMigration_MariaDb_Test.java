package com.beautyshop.integration;

import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "GIO_VIET_NAM_UPGRADE_URL", matches = ".+")
class GioVietNamMigration_MariaDb_Test {
    @Test
    void chuyenGioCuQuaNuaDemVaGiuHanCungMaNghiepVu() throws Exception {
        String url = System.getenv("GIO_VIET_NAM_UPGRADE_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        Flyway.configure().dataSource(url, user, password).target("27").load().migrate();

        try (var connection = DriverManager.getConnection(url, user, password); var sql = connection.createStatement()) {
            sql.execute("SET time_zone = '+00:00'");
            sql.execute("""
                INSERT INTO nguoi_dung(ma_nguoi_dung,email,mat_khau_bam,ho_ten,vai_tro,ngay_tao)
                VALUES (70001,'qa-time-old@example.invalid','fixture','Fixture','CUSTOMER','2026-01-01 17:30:00.123456')
                """);
            sql.execute("""
                INSERT INTO yeu_cau_dat_lai_mat_khau
                    (ma_nguoi_dung,token_bam,ngay_tao,het_han_luc,nguon_yeu_cau,phien_ban_xac_thuc,correlation_id)
                VALUES (70001,UNHEX(REPEAT('AB',32)),'2026-01-01 17:30:00.123456',
                    '2026-01-01 17:45:00.123456','SELF',0,UUID())
                """);
        }

        Flyway current = Flyway.configure().dataSource(url, user, password).load();
        assertThat(current.migrate().migrationsExecuted).isEqualTo(1);
        current.validate();
        assertThat(current.migrate().migrationsExecuted).isZero();

        try (var connection = DriverManager.getConnection(url, user, password); var sql = connection.createStatement()) {
            sql.execute("SET time_zone = '-04:00'");
            try (var row = sql.executeQuery("""
                SELECT CAST(u.ngay_tao AS CHAR), u.ma_hien_thi, CAST(r.het_han_luc AS CHAR), r.da_su_dung_luc,
                       TIMESTAMPDIFF(MINUTE,r.ngay_tao,r.het_han_luc)
                FROM nguoi_dung u JOIN yeu_cau_dat_lai_mat_khau r USING(ma_nguoi_dung)
                WHERE u.ma_nguoi_dung = 70001
                """)) {
                assertThat(row.next()).isTrue();
                assertThat(row.getString(1)).isEqualTo("2026-01-02 00:30:00.123456");
                assertThat(row.getString(2)).startsWith("KH02012026-");
                assertThat(row.getString(3)).isEqualTo("2026-01-02 00:45:00.123456");
                assertThat(row.getObject(4)).isNull();
                assertThat(row.getInt(5)).isEqualTo(15);
            }
            sql.execute("""
                INSERT INTO nguoi_dung(ma_nguoi_dung,email,mat_khau_bam,ho_ten,vai_tro,ngay_tao)
                VALUES (70002,'qa-time-new@example.invalid','fixture','Fixture','CUSTOMER','2026-01-02 17:30:00')
                """);
            try (var row = sql.executeQuery("SELECT ma_hien_thi FROM nguoi_dung WHERE ma_nguoi_dung=70002")) {
                assertThat(row.next()).isTrue();
                assertThat(row.getString(1)).startsWith("KH02012026-");
            }
            sql.execute("""
                INSERT INTO nguoi_dung(ma_nguoi_dung,email,mat_khau_bam,ho_ten,vai_tro)
                VALUES (70003,'qa-time-default@example.invalid','fixture','Fixture','CUSTOMER')
                """);
            try (var row = sql.executeQuery("""
                SELECT TIMESTAMPDIFF(SECOND, ngay_tao, TIMESTAMPADD(HOUR,7,UTC_TIMESTAMP(6)))
                FROM nguoi_dung WHERE ma_nguoi_dung=70003
                """)) {
                assertThat(row.next()).isTrue();
                assertThat(row.getLong(1)).isBetween(0L, 5L);
            }
        }
    }
}
