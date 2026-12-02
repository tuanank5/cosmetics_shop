import java.sql.DriverManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class ChatFixture {
    public static void main(String[] args) throws Exception {
        String url = System.getenv("DB_URL");
        if (!url.equals("jdbc:mariadb://127.0.0.1:53362/fi03_chat")) throw new IllegalArgumentException();
        var hash = new BCryptPasswordEncoder().encode(System.getenv("CHAT_QA_PASSWORD"));
        try (var db = DriverManager.getConnection(url,System.getenv("DB_USER"),System.getenv("DB_PASSWORD"));
             var stmt = db.prepareStatement("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,?,?)")) {
            for (String[] user : new String[][]{{"buyer","CUSTOMER"},{"staff","ADMIN"}}) {
                stmt.setString(1,user[0]+"@example.invalid");
                stmt.setString(2,hash);
                stmt.setString(3,"QA");
                stmt.setString(4,user[1]);
                stmt.executeUpdate();
            }
        }
    }
}
