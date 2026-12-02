import org.flywaydb.core.Flyway;
import java.sql.DriverManager;
class Upgrade {
    public static void main(String[] args) throws Exception {
        var user = args.length == 0 ? "fi03_upgrade" : "fi03_upgrade_chat";
        var url = "jdbc:mariadb://127.0.0.1:53362/" + user;
        var password = System.getenv("DB_PASSWORD");
        var cfg = Flyway.configure().dataSource(url, user, password);
        cfg.target(args.length == 0 ? "30" : "32").load().migrate();
        try (var db = DriverManager.getConnection(url,user,password); var sql = db.createStatement()) {
            sql.executeUpdate("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES ('Upgrade QA','upgrade-qa')");
            var flyway = Flyway.configure().dataSource(url,user,password).target(args.length == 0 ? "32" : "33").load();
            if (flyway.migrate().migrationsExecuted != 1) throw new AssertionError();
            flyway.validate();
            if (flyway.migrate().migrationsExecuted != 0) throw new AssertionError();
            try(var rows = sql.executeQuery("SELECT ten_danh_muc FROM danh_muc WHERE duong_dan='upgrade-qa'")) {
                if(!rows.next() || !"Upgrade QA".equals(rows.getString(1))) throw new AssertionError();
            }
            System.out.println("PASS upgrade through V" + flyway.info().current().getVersion() + "; validate; second migrate zero; catalog fixture preserved");
        }
    }
}
