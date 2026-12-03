package com.beautyshop.integration;

import static org.assertj.core.api.Assertions.assertThat;
import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "REFUND_MIGRATION_FIXTURE", matches = "true")
class HoanTienMigration_MariaDb_Test {
    @Test
    void freshTuV1VaValidate() throws Exception {
        var flyway = flyway("REFUND_FRESH_URL", "latest");
        int pending=flyway.info().pending().length;
        assertThat(flyway.migrate().migrationsExecuted).isEqualTo(pending);
        flyway.validate();
        MigrationManifest.assertComplete(flyway);
    }

    @Test
    void nangV11CoAttemptVaV12CoYeuCauCho() throws Exception {
        String bien = "REFUND_UPGRADE_URL";
        assertThat(flyway(bien, "11").migrate().migrationsExecuted).isEqualTo(11);
        try (var conn = DriverManager.getConnection(System.getenv(bien), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
             var sql = conn.createStatement()) {
            sql.executeUpdate("""
                INSERT INTO nguoi_dung (ma_nguoi_dung,email,mat_khau_bam,ho_ten,vai_tro)
                VALUES (1,'migration@example.invalid','fixture','Fixture','CUSTOMER'),
                       (2,'admin-migration@example.invalid','fixture','Fixture','ADMIN')
                """);
            sql.executeUpdate("""
                INSERT INTO don_hang (ma_don_hang,ma_don_hang_hien_thi,ma_nguoi_dung,ten_nguoi_nhan,sdt_nguoi_nhan,
                    dia_chi_khi_dat,tam_tinh,tong_thanh_toan,trang_thai,phuong_thuc_thanh_toan)
                VALUES (1,'FIXTURE-RETRO',1,'Fixture','0900000000','Fixture',100000,100000,'EXPIRED','MOMO')
                """);
            sql.executeUpdate("""
                INSERT INTO lan_thanh_toan (ma_don_hang,ma_yeu_cau,cong_thanh_toan,so_tien,trang_thai,
                    ma_giao_dich_cong,ngay_thanh_toan)
                VALUES (1,'fixture-late','MOMO_MOCK',100000,'REFUND_PENDING','123',UTC_TIMESTAMP())
                """);
            assertThat(flyway(bien, "12").migrate().migrationsExecuted).isEqualTo(1);
            sql.executeUpdate("""
                INSERT INTO so_hoan_tien (ma_yeu_cau_hoan,ma_lan_thanh_toan,cong_thanh_toan,so_tien_thuc_thu,
                    so_tien_yeu_cau,trang_thai,nguon_thuc_thu,correlation_id,khoa_idempotency,ma_nguoi_tao,
                    ma_nguoi_cap_nhat,ngay_tao,ngay_cap_nhat)
                VALUES (UUID(),1,'MOMO_MOCK',100000,100000,'PENDING','MOCK',UUID(),UUID(),2,2,UTC_TIMESTAMP(),UTC_TIMESTAMP())
                """);
            var moi = flyway(bien, "latest");
            int pending=moi.info().pending().length;
            assertThat(moi.migrate().migrationsExecuted).isEqualTo(pending);
            MigrationManifest.assertComplete(moi);
            moi.validate();
            assertThat(moi.migrate().migrationsExecuted).isZero();
            try (var rows = sql.executeQuery("SELECT trang_thai,ma_giao_dich_cong,so_tien FROM lan_thanh_toan")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("REFUND_PENDING");
                assertThat(rows.getString(2)).isEqualTo("123");
                assertThat(rows.getLong(3)).isEqualTo(100000);
                assertThat(rows.next()).isFalse();
            }
            try (var rows = sql.executeQuery("SELECT trang_thai, ngay_thuc_chi FROM so_hoan_tien")) {
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString(1)).isEqualTo("PENDING");
                assertThat(rows.getTimestamp(2)).isNull();
                assertThat(rows.next()).isFalse();
            }
        }
    }

    private Flyway flyway(String bien, String target) {
        String url = System.getenv(bien);
        if (url == null || !url.matches("jdbc:mariadb://127\\.0\\.0\\.1:[0-9]+/refund_(fresh|upgrade)")) {
            throw new IllegalStateException("Cần schema fixture riêng trên loopback.");
        }
        return Flyway.configure().dataSource(url, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))
            .locations("classpath:db/migration").target(target).load();
    }
}
