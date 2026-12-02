package com.beautyshop.bootstrap;

import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "V17_COLLATION_FIXTURE", matches = "true")
class MariaDbCollationPreflight_MariaDb_Test {
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    @Test
    void blocksEmptyMismatchBeforeHistoryCreation() throws Exception {
        String url = fixture("empty_bad");
        assertThatThrownBy(() -> migrate(url)).isInstanceOf(FlywayException.class)
            .hasMessageContaining("BEAUTYSHOP_DB_COLLATION_MISMATCH", "expected", "utf8mb4_unicode_ci");
        assertThat(query(url, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()"))
            .isEqualTo("0");
    }

    @Test
    void usesExistingParentAtV16AndVerifiesCompletedV17() throws Exception {
        String url = fixture("upgrade");
        var config = Flyway.configure().dataSource(url, USER, PASSWORD);
        config.target("16").load().migrate();
        String parent = query(url, """
            SELECT COLLATION_NAME FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='chien_dich_thong_bao' AND COLUMN_NAME='ma_chien_dich'
            """);
        alter(url, "utf8mb4_unicode_ci");
        assertThatThrownBy(() -> migrate(url)).isInstanceOf(FlywayException.class)
            .hasMessageContaining("BEAUTYSHOP_DB_COLLATION_MISMATCH", "collation=" + parent);
        assertThat(query(url, "SELECT MAX(version * 1) FROM flyway_schema_history")).isEqualTo("16");
        alter(url, parent);
        migrate(url);
        assertThat(query(url, "SELECT checksum FROM flyway_schema_history WHERE version='17' AND success=1"))
            .isEqualTo("1516480124");
        alter(url, "utf8mb4_unicode_ci");
        migrate(url);
    }

    @Test
    void recognizesRealFailedMigrationAndPreservesPartialDdl() throws Exception {
        String url = fixture("failed");
        assertThatThrownBy(() -> Flyway.configure().dataSource(url, USER, PASSWORD).load().migrate())
            .isInstanceOf(FlywayException.class).hasMessageContaining("1005", "thu_quang_cao");
        String before = query(url, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()");
        assertThatThrownBy(() -> migrate(url)).isInstanceOf(FlywayException.class)
            .hasMessageContaining("BEAUTYSHOP_DB_V17_FAILED", "checksum=1516480124");
        assertThat(query(url, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()"))
            .isEqualTo(before);
        assertThat(query(url, "SELECT success FROM flyway_schema_history WHERE version='17'")).isEqualTo("0");
        assertThat(query(url, """
            SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE()
            AND TABLE_NAME='chien_dich_thong_bao' AND COLUMN_NAME IN ('hieu_luc_tu','hieu_luc_den')
            """)).isEqualTo("2");
    }

    private static String fixture(String suffix) {
        String base = System.getenv("V17_COLLATION_FIXTURE_URL");
        assertThat(base).matches("jdbc:mariadb://127\\.0\\.0\\.1:[0-9]+/qa_v17_[0-9a-f]+_");
        return base + suffix;
    }

    private static void migrate(String url) {
        LocalDatabaseMigration.migrate(url, USER, PASSWORD);
    }

    private static void alter(String url, String collation) throws Exception {
        assertThat(collation).matches("utf8mb4_[a-z0-9_]+");
        try (var connection = DriverManager.getConnection(url, USER, PASSWORD);
             var sql = connection.createStatement()) {
            sql.executeUpdate("ALTER DATABASE CHARACTER SET utf8mb4 COLLATE " + collation);
        }
    }

    private static String query(String url, String query) throws Exception {
        try (var connection = DriverManager.getConnection(url, USER, PASSWORD);
             var sql = connection.createStatement();
             var row = sql.executeQuery(query)) {
            assertThat(row.next()).isTrue();
            return row.getString(1);
        }
    }
}
