import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
class Reuse {
 public static void main(String[] args) {
  var j=JdbcClient.create(new DriverManagerDataSource(System.getenv("DB_URL"),"pr50_ui",System.getenv("DB_PASSWORD")));
  j.sql("UPDATE nguoi_dung SET mat_khau_bam=? WHERE email IN ('customer@example.invalid','admin@example.invalid')").param(new BCryptPasswordEncoder().encode(System.getenv("RETURN_PASS"))).update();
 }
}
