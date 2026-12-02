import java.sql.DriverManager;

import org.flywaydb.core.Flyway;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class DisplayUpgrade {
    public static void main(String[] args) throws Exception {
        String user = System.getenv("DB_USER");
        String pwd = System.getenv("DB_PASSWORD");
        String url = System.getenv("DB_URL");
        if (!"jdbc:mariadb://127.0.0.1:53362/time02_display".equals(url)) throw new IllegalArgumentException();
        var flyway = Flyway.configure().dataSource(url,user,pwd).load();
        if (args.length == 0) Flyway.configure().dataSource(url,user,pwd).target("33").load().migrate();
        if (!"33".equals(flyway.info().current().getVersion().toString())) throw new AssertionError("Expected main V33");
        if (args.length == 0) {
            try (var c = DriverManager.getConnection(url,user,pwd); var s = c.createStatement()) {
                try (var admin = c.prepareStatement("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro,ngay_tao) VALUES ('time-admin@example.invalid',?,'QA','ADMIN','2026-12-03 04:29:55')")) {
                    admin.setString(1,new BCryptPasswordEncoder().encode(System.getenv("TIME02_LOGIN")));
                    admin.executeUpdate();
                }
                s.executeUpdate("""
                    INSERT INTO phieu_giam_gia(ma_ap_dung,loai_giam_gia,gia_tri_giam,gioi_han_su_dung,bat_dau_luc,ket_thuc_luc)
                    VALUES ('TIME02','FIXED',10000,2,'2026-12-02 21:29:55','2026-12-31 20:15:00')
                    """);
            }
        } else {
            flyway.validate();
            if (flyway.migrate().migrationsExecuted != 0) throw new AssertionError("Unexpected migration");
            flyway.validate();
            System.out.println("PASS validate V33 and zero migrations");
        }
    }
}
