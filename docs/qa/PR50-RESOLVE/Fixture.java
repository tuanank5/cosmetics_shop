import java.sql.DriverManager;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class Fixture {
    public static void main(String[] args) {
        String url = System.getenv("DB_URL");
        if (!url.endsWith("/pr50_ui")) throw new IllegalArgumentException();
        var jdbc = JdbcClient.create(new DriverManagerDataSource(url,"pr50_ui",System.getenv("DB_PASSWORD")));
        org.flywaydb.core.Flyway.configure().dataSource(url,"pr50_ui",System.getenv("DB_PASSWORD")).load().migrate();
        var hash = new BCryptPasswordEncoder().encode(System.getenv("PR50_PASS"));
        for (String role : new String[]{"CUSTOMER","ADMIN"}) {
            jdbc.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,?,?)")
                .params(role.toLowerCase()+"@example.invalid",hash,"QA",role).update();
        }
        long buyer = jdbc.sql("SELECT ma_nguoi_dung FROM nguoi_dung WHERE vai_tro='CUSTOMER'").query(Long.class).single();
        jdbc.sql("INSERT INTO dia_chi_nguoi_dung(ma_nguoi_dung,ten_nguoi_nhan,so_dien_thoai,dia_chi_chi_tiet,la_mac_dinh) VALUES (?,'QA','0900000000','QA',TRUE)").param(buyer).update();
        long dm = jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES ('QA','qa') RETURNING ma_danh_muc").query(Long.class).single();
        long th = jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES ('QA','qa') RETURNING ma_thuong_hieu").query(Long.class).single();
        long sp = jdbc.sql("INSERT INTO san_pham(ma_danh_muc,ma_thuong_hieu,ten_san_pham,duong_dan) VALUES (?,?,'QA','qa') RETURNING ma_san_pham").params(dm,th).query(Long.class).single();
        long sku = jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES (?,'QA','QA',100000,10) RETURNING ma_bien_the").param(sp).query(Long.class).single();
        long order = jdbc.sql("""
            INSERT INTO don_hang(ma_don_hang_hien_thi,ma_nguoi_dung,ten_nguoi_nhan,sdt_nguoi_nhan,dia_chi_khi_dat,tam_tinh,tong_thanh_toan,trang_thai,phuong_thuc_thanh_toan,ngay_giao_thanh_cong)
            VALUES ('PR50-QA',?,'QA','0900000000','QA',300000,300000,'DELIVERED','COD',UTC_TIMESTAMP()-INTERVAL 1 DAY) RETURNING ma_don_hang
            """).param(buyer).query(Long.class).single();
        jdbc.sql("INSERT INTO lan_thanh_toan(ma_don_hang,ma_yeu_cau,cong_thanh_toan,so_tien,trang_thai) VALUES (?,?,'COD',300000,'PAID')").params(order,"COD-"+order).update();
        jdbc.sql("INSERT INTO chi_tiet_don_hang(ma_don_hang,ma_bien_the,sku_khi_dat,ten_san_pham_khi_dat,ten_bien_the_khi_dat,don_gia,so_luong) VALUES (?,?,'QA','QA','QA',100000,3)").params(order,sku).update();
        jdbc.sql("""
            INSERT INTO phieu_giam_gia(ma_ap_dung,loai_giam_gia,gia_tri_giam,gioi_han_su_dung,bat_dau_luc,ket_thuc_luc,cho_phep_goi_y)
            VALUES ('PR50','FIXED',10000,100,UTC_TIMESTAMP()-INTERVAL 1 DAY,'2030-12-31 21:29:55',TRUE)
            """).update();
        System.out.println("FIXTURE "+order+" "+sku);
    }
}
