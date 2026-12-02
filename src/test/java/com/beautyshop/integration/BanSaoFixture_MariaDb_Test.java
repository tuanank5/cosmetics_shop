package com.beautyshop.integration;

import com.beautyshop.backup.BanSaoFixture_Manifest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoClients;
import com.mongodb.client.model.IndexOptions;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"app.ai.enabled=false", "app.history.enabled=false", "app.history.cleanup-enabled=false"})
@EnabledIfEnvironmentVariable(named = "BACKUP_SYNTHETIC_FIXTURE", matches = "true")
class BanSaoFixture_MariaDb_Test {
    private static final List<String> COLLECTIONS = List.of("danh_gia", "cuoc_tu_van", "luot_tu_van");
    private static final String ANH = "f183b270-8a75-470e-9989-3b44b50c19bf.png";
    private static final String URL_ANH = "/uploads/sku/" + ANH;
    @Autowired DataSource dataSource;
    @Autowired JdbcClient jdbc;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encoder;

    @Test
    void dumpVaPhucHoiSqlBsonIndexVaAnhSangDichRieng() throws Exception {
        String jdbcUrl = System.getenv("DB_URL");
        assertThat(jdbcUrl).matches("jdbc:mariadb://127\\.0\\.0\\.1:[0-9]+/account_app");
        String port = jdbcUrl.substring(jdbcUrl.lastIndexOf(':') + 1, jdbcUrl.lastIndexOf('/'));
        Path target = Path.of("target").toAbsolutePath().normalize();
        Path dataDir = Path.of(jdbc.sql("SELECT @@datadir").query(String.class).single()).normalize();
        assertThat(dataDir.startsWith(target)).isTrue();
        assertThat(dataDir.getParent().getFileName().toString()).startsWith("account-fixture-");
        try (var conn = dataSource.getConnection()) {
            assertThat(conn.getCatalog()).isEqualTo("account_app");
        }
        Path work = Files.createTempDirectory(target, "backup-fixture-");
        Path payload = Files.createDirectory(work.resolve("payload"));
        Path uploads = Files.createDirectory(payload.resolve("uploads"));
        Files.write(uploads.resolve(ANH), Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jRZkAAAAASUVORK5CYII="));
        DuLieuFixture fixture = duLieuSql();
        var nguon = new LichSuMongoFixture();
        try {
            var dich = new LichSuMongoFixture();
            try (var mongoNguon = MongoClients.create(nguon.uri()); var mongoDich = MongoClients.create(dich.uri())) {
                var source = mongoNguon.getDatabase(nguon.db);
                var restored = mongoDich.getDatabase(dich.db);
                for (String collection : COLLECTIONS) {
                    var col = source.getCollection(collection);
                    Document ownerKey = new Document("maNguoiDung", 1).append("maCuoc", 1);
                    Document index = switch (collection) {
                        case "danh_gia" -> new Document("maChiTietDonHang", 1);
                        case "luot_tu_van" -> ownerKey.append("seq", -1);
                        default -> ownerKey;
                    };
                    col.createIndex(index, new IndexOptions().unique(true));
                    col.insertOne(new Document("maNguoiDung", fixture.owner()).append("maCuoc", "fixture")
                        .append("maChiTietDonHang", fixture.muc()).append("seq", 1));
                }
                Instant snapshot = Instant.now();
                Path sql = payload.resolve("database.sql");
                chayMaria(work, port, "mariadb-dump", null, "--single-transaction", "--result-file=" + sql, "account_app");
                nguon.command(Map.of(), "mongodump.exe", "--uri", nguon.uri(), "--out", payload.resolve("mongo").toString());

                var json = new ObjectMapper();
                var verifier = new BanSaoFixture_Manifest(json);
                String flyway = jdbc.sql("SELECT version FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1")
                    .query(String.class).single();
                var manifest = verifier.lap(payload, System.getenv("BACKUP_FIXTURE_REVISION"), flyway, snapshot, nguon.db, Set.of(ANH));
                Path manifestFile = work.resolve("manifest.json");
                json.writerWithDefaultPrettyPrinter().writeValue(manifestFile.toFile(), manifest);
                verifier.kiemTra(payload, json.readValue(manifestFile.toFile(), BanSaoFixture_Manifest.Manifest.class), Set.of(ANH));

                String schema = "backup_restore_" + UUID.randomUUID().toString().replace("-", "");
                jdbc.sql("CREATE DATABASE " + schema + " CHARACTER SET utf8mb4").update();
                chayMaria(work, port, "mariadb", sql, schema);
                try (var sqlDich = DriverManager.getConnection("jdbc:mariadb://127.0.0.1:" + port + "/" + schema,
                    System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))) {
                    JdbcClient restoredSql = JdbcClient.create(new org.springframework.jdbc.datasource.SingleConnectionDataSource(sqlDich, true));
                    assertThat(restoredSql.sql("SELECT COUNT(*) FROM nguoi_dung WHERE ma_nguoi_dung=?")
                        .param(fixture.owner()).query(Long.class).single()).isEqualTo(1L);
                    assertThat(restoredSql.sql("SELECT so_luong_trong_kho FROM bien_the_san_pham WHERE url_hinh_anh=?")
                        .param(URL_ANH).query(Integer.class).single()).isEqualTo(10);
                    assertThat(restoredSql.sql("""
                        SELECT version FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1
                        """).query(String.class).single()).isEqualTo(flyway);
                    assertThat(restoredSql.sql("""
                        SELECT CONCAT(d.trang_thai, '/', l.trang_thai, '/', h.trang_thai, '/',
                                      h.so_tien_thuc_thu, '/', g.trang_thai, '/', p.so_luot_da_dung)
                        FROM don_hang d JOIN chi_tiet_don_hang c USING (ma_don_hang)
                        JOIN lan_thanh_toan l USING (ma_don_hang) JOIN so_hoan_tien h USING (ma_lan_thanh_toan)
                        JOIN tam_giu_phieu_giam_gia g USING (ma_don_hang)
                        JOIN phieu_giam_gia p ON p.ma_phieu_giam_gia = g.ma_phieu_giam_gia
                        WHERE c.ma_chi_tiet_don_hang = ? AND d.ma_nguoi_dung = ?
                        """).params(fixture.muc(), fixture.owner()).query(String.class).single())
                        .isEqualTo("DELIVERED/PAID/PENDING/45000/CONSUMED/1");
                }
                dich.command(Map.of(), "mongorestore.exe", "--host", "127.0.0.1", "--port", Integer.toString(dich.port),
                    "--nsFrom", nguon.db + ".*", "--nsTo", dich.db + ".*", "--stopOnError", payload.resolve("mongo").toString());
                for (String collection : COLLECTIONS) {
                    var col = restored.getCollection(collection);
                    assertThat(col.countDocuments()).isOne();
                    assertThat(col.find().first()).isEqualTo(source.getCollection(collection).find().first());
                    assertThat(col.listIndexes()).containsExactlyInAnyOrderElementsOf(source.getCollection(collection).listIndexes());
                }
                if ("true".equals(System.getenv("ADMIN_PLUS_ARCHIVE_TEST"))) {
                    var process=new ProcessBuilder("python","docs/qa/ADMIN-PLUS/archive_fixture.py",work.toString(),
                        nguon.uri(),nguon.db,dich.uri(),dich.db).redirectErrorStream(true)
                        .redirectOutput(work.resolve("encrypted-restore.log").toFile()).start();
                    try {
                        assertThat(process.waitFor(150,TimeUnit.SECONDS)).isTrue();
                        assertThat(process.exitValue()).as("encrypted-restore.log").isZero();
                    } finally { process.destroyForcibly(); }
                    for (String collection:COLLECTIONS) {
                        var col=mongoDich.getDatabase("encrypted_qa").getCollection(collection);
                        assertThat(col.find().first()).isEqualTo(source.getCollection(collection).find().first());
                        assertThat(col.listIndexes()).containsExactlyInAnyOrderElementsOf(source.getCollection(collection).listIndexes());
                    }
                }
                Path anhDich = Files.createDirectory(work.resolve("uploads-khoi-phuc")).resolve(ANH);
                Files.copy(uploads.resolve(ANH), anhDich);
                assertThat(Files.mismatch(uploads.resolve(ANH), anhDich)).isEqualTo(-1);
                System.out.println("[BACKUP fixture] PASS MariaDB V" + flyway
                    + " order/attempt/refund/voucher/stock, MongoDB 3 collections/indexes, SQL owner and SKU image");
            } finally {
                dich.stop();
            }
        } finally {
            nguon.stop();
        }
    }

    private DuLieuFixture duLieuSql() {
        long owner = taoNguoiDung("CUSTOMER");
        long admin = taoNguoiDung("ADMIN");
        long dm = jdbc.sql("INSERT INTO danh_muc (ten_danh_muc, duong_dan) VALUES ('Fixture Backup', 'fixture-backup') RETURNING ma_danh_muc")
            .query(Long.class).single();
        long th = jdbc.sql("INSERT INTO thuong_hieu (ten_thuong_hieu, duong_dan) VALUES ('Fixture Backup', 'fixture-backup') RETURNING ma_thuong_hieu")
            .query(Long.class).single();
        long sp = jdbc.sql("""
            INSERT INTO san_pham (ma_danh_muc, ma_thuong_hieu, ten_san_pham, duong_dan)
            VALUES (?, ?, 'Fixture Backup', 'fixture-backup') RETURNING ma_san_pham
            """).params(dm, th).query(Long.class).single();
        long sku = jdbc.sql("""
            INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho, url_hinh_anh)
            VALUES (?, 'BACKUP-QA', 'Fixture Backup', 25000, 10, ?) RETURNING ma_bien_the
            """).params(sp, URL_ANH).query(Long.class).single();
        long phieu = jdbc.sql("""
            INSERT INTO phieu_giam_gia (ma_ap_dung, loai_giam_gia, gia_tri_giam, gioi_han_su_dung, so_luot_da_dung,
                bat_dau_luc, ket_thuc_luc)
            VALUES ('BACKUP-QA', 'FIXED', 5000, 10, 1, TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) + INTERVAL 1 DAY)
            RETURNING ma_phieu_giam_gia
            """).query(Long.class).single();
        long don = jdbc.sql("""
            INSERT INTO don_hang (ma_don_hang_hien_thi, ma_nguoi_dung, ten_nguoi_nhan, sdt_nguoi_nhan,
                dia_chi_khi_dat, tam_tinh, so_tien_giam, phi_van_chuyen, tong_thanh_toan, trang_thai,
                phuong_thuc_thanh_toan, ngay_giao_thanh_cong)
            VALUES ('BACKUP-QA', ?, 'Fixture', '000', 'Fixture', 25000, 5000, 25000, 45000, 'DELIVERED', 'COD', TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))
            RETURNING ma_don_hang
            """).param(owner).query(Long.class).single();
        long muc = jdbc.sql("""
            INSERT INTO chi_tiet_don_hang (ma_don_hang, ma_bien_the, sku_khi_dat, ten_san_pham_khi_dat,
                ten_bien_the_khi_dat, don_gia, so_luong, giam_hang)
            VALUES (?, ?, 'BACKUP-QA', 'Fixture', 'Fixture', 25000, 1, 5000) RETURNING ma_chi_tiet_don_hang
            """).params(don, sku).query(Long.class).single();
        jdbc.sql("""
            INSERT INTO tam_giu_phieu_giam_gia (ma_phieu_giam_gia, ma_don_hang, trang_thai, so_tien_giam)
            VALUES (?, ?, 'CONSUMED', 5000)
            """).params(phieu, don).update();
        long lan = jdbc.sql("""
            INSERT INTO lan_thanh_toan (ma_don_hang, ma_yeu_cau, cong_thanh_toan, so_tien, trang_thai, ngay_thanh_toan)
            VALUES (?, 'BACKUP-QA', 'COD', 45000, 'PAID', TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))) RETURNING ma_lan_thanh_toan
            """).param(don).query(Long.class).single();
        jdbc.sql("""
            INSERT INTO so_hoan_tien (ma_yeu_cau_hoan, ma_lan_thanh_toan, cong_thanh_toan, so_tien_thuc_thu,
                so_tien_yeu_cau, trang_thai, nguon_thuc_thu, correlation_id, khoa_idempotency,
                ma_nguoi_tao, ma_nguoi_cap_nhat, ngay_tao, ngay_cap_nhat)
            VALUES (UUID(), ?, 'COD', 45000, 45000, 'PENDING', 'COD_RECORDED', UUID(), UUID(), ?, ?, TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))
            """).params(lan, admin, admin).update();
        return new DuLieuFixture(owner, muc);
    }

    private long taoNguoiDung(String vaiTro) {
        return jdbc.sql("""
            INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro)
            VALUES (?, ?, 'Fixture', ?) RETURNING ma_nguoi_dung
            """).params(UUID.randomUUID() + "@example.invalid", encoder.encode(UUID.randomUUID().toString()), vaiTro)
            .query(Long.class).single();
    }

    private record DuLieuFixture(long owner, long muc) {}

    private void chayMaria(Path work, String port, String tool, Path sql, String... args) throws Exception {
        var log = work.resolve(tool + ".log");
        var cmd = new java.util.ArrayList<>(List.of("C:/Program Files/MariaDB 12.2/bin/" + tool + ".exe",
            "--no-defaults", "--skip-ssl", "--protocol=tcp", "--host=127.0.0.1", "--port=" + port, "--user=root"));
        cmd.addAll(List.of(args));
        var builder = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(log.toFile());
        builder.environment().put("MYSQL_PWD", System.getenv("DB_PASSWORD"));
        if (sql != null) {
            builder.redirectInput(sql.toFile());
        }
        var process = builder.start();
        try {
            assertThat(process.waitFor(45, TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).as("%s failed, see fixture log in target", tool).isZero();
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }
}
