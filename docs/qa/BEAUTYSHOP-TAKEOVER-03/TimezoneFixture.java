import java.sql.DriverManager;
import org.flywaydb.core.Flyway;

public class TimezoneFixture {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mariadb://127.0.0.1:53362/fi03_vn_seed";
        String user = "fi03_vn_seed";
        String password = System.getenv("DB_PASSWORD");
        var current = Flyway.configure().dataSource(url, user, password).load();
        current.migrate();
        current.validate();
        System.out.println("FROM V" + current.info().current().getVersion());
        try (var db = DriverManager.getConnection(url, user, password); var sql = db.createStatement()) {
            sql.execute("SET time_zone='+07:00'");
            sql.execute("SET timestamp=UNIX_TIMESTAMP('2026-12-01 03:15:00')");
            sql.executeUpdate("""
                INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro,ngay_tao)
                VALUES ('qa-local@example.invalid','fixture','QA','CUSTOMER',CURRENT_TIMESTAMP(6))
                """);
            sql.execute("SET time_zone='+00:00'");
            sql.executeUpdate("""
                INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro,ngay_tao)
                VALUES ('qa-utc@example.invalid','fixture','QA','CUSTOMER',CURRENT_TIMESTAMP(6))
                """);
            try (var r = sql.executeQuery("SELECT email,ngay_tao FROM nguoi_dung ORDER BY email")) {
                while(r.next()) System.out.println("before " + r.getString(1) + " " + r.getString(2));
            }
            var upgrade = Flyway.configure().locations("classpath:db/migration","filesystem:target/fi03-time-migration")
                .dataSource(url,user,password).load();
            if (upgrade.migrate().migrationsExecuted != 1) throw new AssertionError();
            upgrade.validate();
            try (var r = sql.executeQuery("SELECT email,ngay_tao FROM nguoi_dung ORDER BY email")) {
                boolean preserved = true;
                while(r.next()) {
                    String actual = r.getString(2);
                    preserved &= actual.startsWith("2026-12-01 03:15:00");
                    System.out.printf("%s after %s expected 2026-12-01 03:15:00 actual %s%n",
                        actual.startsWith("2026-12-01 03:15:00") ? "PASS" : "FAIL",r.getString(1),actual);
                }
                if (!preserved) throw new AssertionError("Legacy local time shifted twice");
            }
        }
    }
}
