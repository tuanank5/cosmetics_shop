package com.beautyshop.bootstrap;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.flywaydb.core.api.FlywayException;

/** Checks the V14/V17 foreign-key dependency before Flyway writes schema history or DDL. */
final class MariaDbCollationPreflight {
    private static final String RUNBOOK = "docs/deployment/01-local-db-and-flyway.md";

    private MariaDbCollationPreflight() {}

    static void check(DataSource dataSource, String historyTable) {
        try (var connection = dataSource.getConnection(); var sql = connection.createStatement()) {
            String schema;
            String version;
            String serverDefault;
            try (var row = sql.executeQuery("SELECT DATABASE(), VERSION(), COLLATION(CONVERT('' USING utf8mb4))")) {
                row.next();
                schema = row.getString(1);
                version = row.getString(2);
                serverDefault = row.getString(3);
            }
            if (!version.contains("MariaDB")) return;

            String charset;
            String collation;
            try (var row = sql.executeQuery("""
                SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
                FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = DATABASE()
                """)) {
                if (!row.next()) throw new FlywayException("Select a BeautyShop MariaDB schema. See " + RUNBOOK);
                charset = row.getString(1);
                collation = row.getString(2);
            }

            String context = "schema=%s MariaDB=%s charset=%s collation=%s"
                .formatted(schema, version, charset, collation);
            var parent = keyColumn(sql, "chien_dich_thong_bao");
            var child = keyColumn(sql, "thu_quang_cao");
            try (var table = connection.prepareStatement("""
                SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=?
                """)) {
                table.setString(1, historyTable);
                boolean historyExists;
                try (var row = table.executeQuery()) {
                    historyExists = row.next();
                }
                if (historyExists) {
                    String quoted = "`" + historyTable.replace("`", "``") + "`";
                    try (var row = sql.executeQuery("SELECT success, checksum FROM " + quoted
                            + " WHERE version='17' ORDER BY success, installed_rank DESC LIMIT 1")) {
                        if (row.next()) {
                            if (!row.getBoolean("success")) {
                                throw new FlywayException("BEAUTYSHOP_DB_V17_FAILED " + context
                                    + " checksum=" + row.getString("checksum") + " parent=" + parent
                                    + " expected=" + (parent == null ? serverDefault : parent.collation())
                                    + ". Inspect and restore an isolated copy. See " + RUNBOOK);
                            }
                            // Completed V17 no longer depends on the current schema default.
                            if (parent == null || !parent.equals(child) || !foreignKeyExists(sql)) {
                                throw new FlywayException("BEAUTYSHOP_DB_V17_SCHEMA_DRIFT " + context
                                    + " parent=" + parent + " child=" + child + ". See " + RUNBOOK);
                            }
                            return;
                        }
                    }
                }
            }
            String expected = parent == null ? serverDefault : parent.collation();
            if (!"utf8mb4".equals(charset) || !collation.equals(expected)) {
                throw new FlywayException("BEAUTYSHOP_DB_COLLATION_MISMATCH " + context
                    + " expected charset=utf8mb4 collation=" + expected + " (utf8mb4 default=" + serverDefault
                    + "). Provision a new schema with the expected collation or inspect an isolated copy. See " + RUNBOOK);
            }
        } catch (SQLException ex) {
            throw new FlywayException("BEAUTYSHOP_DB_PREFLIGHT_FAILED SQLState=" + ex.getSQLState()
                + " errorCode=" + ex.getErrorCode() + ". Check schema access. See " + RUNBOOK);
        }
    }

    private static KeyColumn keyColumn(Statement sql, String table) throws SQLException {
        try (var row = sql.executeQuery("""
            SELECT CHARACTER_SET_NAME, COLLATION_NAME FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA=DATABASE() AND COLUMN_NAME='ma_chien_dich' AND TABLE_NAME='%s'
            """.formatted(table))) {
            return row.next() ? new KeyColumn(row.getString(1), row.getString(2)) : null;
        }
    }

    private static boolean foreignKeyExists(Statement sql) throws SQLException {
        try (ResultSet row = sql.executeQuery("""
            SELECT 1 FROM information_schema.KEY_COLUMN_USAGE
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='thu_quang_cao' AND COLUMN_NAME='ma_chien_dich'
              AND REFERENCED_TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME='chien_dich_thong_bao'
              AND REFERENCED_COLUMN_NAME='ma_chien_dich'
            """)) {
            return row.next();
        }
    }

    private record KeyColumn(String charset, String collation) {}
}
