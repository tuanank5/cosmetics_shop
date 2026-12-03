package com.beautyshop.bootstrap;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.internal.resolver.ChecksumCalculator;
import org.flywaydb.core.internal.resource.StringResource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.assertj.core.api.Assertions.*;

@EnabledIfEnvironmentVariable(named="P01_MARIADB_TEST", matches="true")
class FlywayV34Acceptance_MariaDb_Test {
    private String schema(String suffix) throws Exception {
        String source=System.getenv("DB_URL");
        assertThat(source).matches("jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/qa_master_accept_[a-z0-9_]+");
        String name="qa_master_accept_v34_"+suffix+"_"+UUID.randomUUID().toString().replace("-", "");
        try(var c=connection(source);var s=c.createStatement()) {
            s.executeUpdate("CREATE DATABASE "+name+" CHARACTER SET utf8mb4");
        }
        return source.substring(0, source.lastIndexOf('/')+1)+name;
    }
    private Connection connection(String url)throws SQLException {
        return DriverManager.getConnection(url,System.getenv("DB_USER"),System.getenv("DB_PASSWORD"));
    }
    private Flyway flyway(String url,String target) {
        return Flyway.configure().dataSource(url,System.getenv("DB_USER"),System.getenv("DB_PASSWORD"))
            .ignoreMigrationPatterns(new String[0]).target(target).load();
    }
    @Test void currentAndHistoricalV34HaveDifferentFlywayChecksums() throws Exception {
        String current=Files.readString(Path.of("src/main/resources/db/migration/V34__cap_nhat_sku_va_van_chuyen.sql"));
        var p=new ProcessBuilder("git","show","5ce4e9d:src/main/resources/db/migration/V34__gio_viet_nam.sql").start();
        String old=new String(p.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        assertThat(p.waitFor()).isZero();
        int checksum=ChecksumCalculator.calculate(new StringResource(current));
        int historical=ChecksumCalculator.calculate(new StringResource(old));
        assertThat(historical).isEqualTo(1107788507);
        assertThat(checksum).isNotEqualTo(historical);
        Files.writeString(Path.of("docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/v34-checksums.json"),
            "{\"flyway\":\"11.7.2\",\"current\":"+checksum+",\"historical\":"+historical+"}");
        var manifest=new ArrayList<Map<String,Object>>();
        try(var paths=Files.list(Path.of("src/main/resources/db/migration"))) {
            for(var path:paths.filter(entry->entry.getFileName().toString().matches("V[0-9]+__.*[.]sql")).sorted().toList()) {
                String file=path.getFileName().toString();
                manifest.add(Map.of("version",file.substring(1,file.indexOf("__")),"script",file,"checksum",ChecksumCalculator.calculate(new StringResource(Files.readString(path)))));
            }
        }
        new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(
            Path.of("docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/migration-manifest.json").toFile(),manifest);
    }
    @Test void freshAndV33UpgradePreserveExistingBusinessDataAndHistory() throws Exception {
        String fresh=schema("fresh"), upgrade=schema("upgrade");
        var newest=flyway(fresh,"latest");
        int expected=(int)Arrays.stream(newest.info().all()).filter(m->m.getVersion()!=null).count();
        assertThat(newest.migrate().migrationsExecuted).isEqualTo(expected);
        newest.validate();
        assertThat(newest.info().current().getVersion().toString()).isEqualTo("34");
        var previous=flyway(upgrade,"33");previous.migrate();previous.validate();
        List<String> before=history(upgrade);
        try(var c=connection(upgrade);var s=c.createStatement()) {
            s.executeUpdate("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten) VALUES('v34@example.invalid','fixture','QA')");
            s.executeUpdate("""
                INSERT INTO don_hang(ma_don_hang_hien_thi,ma_nguoi_dung,ten_nguoi_nhan,sdt_nguoi_nhan,dia_chi_khi_dat,
                    tam_tinh,tong_thanh_toan,trang_thai,phuong_thuc_thanh_toan,ngay_tao)
                VALUES('V34-SENTINEL',1,'QA','0','QA',123456,123456,'SHIPPING','COD','2026-11-30 18:15:00')
                """);
            s.executeUpdate("INSERT INTO van_chuyen(ma_don_hang,trang_thai) VALUES(1,'SHIPPING')");
        }
        var upgraded=flyway(upgrade,"latest");
        assertThat(upgraded.migrate().migrationsExecuted).isOne();upgraded.validate();
        assertThat(upgraded.migrate().migrationsExecuted).isZero();
        assertThat(history(upgrade).subList(0,before.size())).isEqualTo(before);
        assertThat(history(upgrade)).isEqualTo(history(fresh));
        try(var c=connection(upgrade);var s=c.createStatement();var r=s.executeQuery("SELECT tong_thanh_toan,ngay_tao FROM don_hang WHERE ma_don_hang_hien_thi='V34-SENTINEL'")) {
            assertThat(r.next()).isTrue();assertThat(r.getBigDecimal(1)).isEqualByComparingTo("123456");
            assertThat(r.getTimestamp(2).toLocalDateTime()).isEqualTo(java.time.LocalDateTime.of(2026,11,30,18,15));
        }
        Files.writeString(Path.of("docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/v34-qa.json"),
            "{\"fresh\":\""+fresh.substring(fresh.lastIndexOf('/')+1)+"\",\"upgrade\":\""+upgrade.substring(upgrade.lastIndexOf('/')+1)+"\",\"migration_count\":"+expected+",\"upgrade_executed\":1,\"replay_executed\":0,\"history_equal\":true,\"sentinel_unchanged\":true}");
    }
    private List<String> history(String url)throws Exception {
        var result=new ArrayList<String>();
        try(var c=connection(url);var s=c.createStatement();var r=s.executeQuery("SELECT version,description,script,checksum,success FROM flyway_schema_history ORDER BY installed_rank")) {
            while(r.next())result.add(r.getString(1)+":"+r.getString(2)+":"+r.getString(3)+":"+r.getInt(4)+":"+r.getBoolean(5));
        }
        return result;
    }
}
