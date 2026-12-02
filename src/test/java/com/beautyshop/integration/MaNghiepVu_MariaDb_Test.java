package com.beautyshop.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@EnabledIfEnvironmentVariable(named = "CORE01_FRESH_URL", matches = "jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/core01_qa_[0-9_]+")
class MaNghiepVu_MariaDb_Test {
    private final DriverManagerDataSource db = new DriverManagerDataSource(System.getenv("CORE01_FRESH_URL"),
        System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
    private final JdbcClient jdbc = JdbcClient.create(db);
    private static final String INSERT = """
        INSERT INTO don_hang (ma_don_hang_hien_thi, ma_nguoi_dung, ten_nguoi_nhan, sdt_nguoi_nhan,
            dia_chi_khi_dat, tam_tinh, tong_thanh_toan, trang_thai, phuong_thuc_thanh_toan, ngay_tao)
        VALUES (?, 1, 'Fixture', '0', 'Fixture', 0, 0, 'PENDING_CONFIRMATION', 'COD', ?)
        RETURNING ma_don_hang_hien_thi
        """;

    @Test
    void capMaQuaNgayRollbackVaNhieuKetNoi() throws Exception {
        assertThat(jdbc.sql("SHOW TABLES").query(String.class).list()).isEmpty();
        Flyway.configure().dataSource(db).target("14").load().migrate();
        jdbc.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES ('qa@example.invalid','fixture','QA','CUSTOMER')").update();
        String truoc = "2026-11-30 23:59:59";
        String sau = "2026-12-01 00:00:00";
        jdbc.sql(INSERT).params("BS-legacy", "2026-11-30 16:59:59").query(String.class).single();
        var v15 = Flyway.configure().dataSource(db).target("15").load();
        v15.migrate();
        assertThat(v15.info().current().getChecksum()).isEqualTo(1961304180);
        var latest = Flyway.configure().dataSource(db).load();
        latest.migrate();
        latest.validate();
        assertThat(jdbc.sql("SELECT ma_don_hang FROM don_hang WHERE ma_don_hang_hien_thi='BS-legacy'").query(Long.class).single()).isEqualTo(1L);
        assertThat(jdbc.sql(INSERT).params("", truoc).query(String.class).single()).isEqualTo("DH30112026-00001");
        assertThat(jdbc.sql(INSERT).params("", sau).query(String.class).single()).isEqualTo("DH01122026-00002");
        try (var conn = db.getConnection(); var stmt = conn.prepareStatement(INSERT)) {
            conn.setAutoCommit(false);
            stmt.setString(1, "");
            stmt.setString(2, sau);
            try (var rows = stmt.executeQuery()) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("DH01122026-00003");
            }
            conn.rollback();
        }
        assertThat(jdbc.sql(INSERT).params("", sau).query(String.class).single()).isEqualTo("DH01122026-00004");
        try (var pool = Executors.newFixedThreadPool(12)) {
            var jobs = IntStream.range(0, 48).<Callable<String>>mapToObj(i ->
                () -> jdbc.sql(INSERT).params("", sau).query(String.class).single()).toList();
            var codes = new HashSet<String>();
            for (var result : pool.invokeAll(jobs)) assertThat(codes.add(result.get())).isTrue();
            assertThat(codes).hasSize(48).contains("DH01122026-00005", "DH01122026-00052");
        }
        jdbc.sql("DELETE FROM don_hang WHERE ma_don_hang_hien_thi='DH01122026-00052'").update();
        assertThat(jdbc.sql(INSERT).params("", sau).query(String.class).single()).isEqualTo("DH01122026-00053");
        String danhMuc = jdbc.sql("""
            INSERT INTO danh_muc(ten_danh_muc, duong_dan) VALUES ('Fixture','fixture') RETURNING ma_hien_thi
            """).query(String.class).single();
        assertThat(danhMuc).matches("DM[0-9]{8}-00001");
        jdbc.sql("ALTER SEQUENCE thu_tu_dh RESTART WITH 100000").update();
        assertThat(jdbc.sql(INSERT).params("", sau).query(String.class).single()).isEqualTo("DH01122026-100000");
    }
}
