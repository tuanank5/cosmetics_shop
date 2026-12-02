package com.beautyshop.integration;

import com.beautyshop.service.GuiThuQuangCao_Worker;
import com.beautyshop.service.ThuQuangCao_Service;
import com.beautyshop.service.ThongBaoKhuyenMai_Service;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"app.promo.initial-delay-ms=3600000","app.notify.sending-enabled=true","app.promo.enabled=true","app.promo.host=127.0.0.1",
    "app.promo.public-url=http://127.0.0.1","app.promo.sender-info=BeautyShop QA","app.promo.batch-size=1"})
@AutoConfigureMockMvc(print=MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named="DB_URL",matches="jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/account_app")
class KhuyenMaiEmail_MariaDb_Test extends DoiTraFixture {
    @Autowired ThuQuangCao_Service thu;
    @Autowired com.beautyshop.backup.QuanLySaoLuu_Service saoLuu;
    @Autowired GuiThuQuangCao_Worker worker;
    @Autowired org.springframework.transaction.support.TransactionTemplate tx;
    private static ServerSocket smtp;
    @DynamicPropertySource
    static void smtp(DynamicPropertyRegistry registry) throws Exception {
        smtp=new ServerSocket(0,1,InetAddress.getLoopbackAddress());
        smtp.setSoTimeout(12000);
        registry.add("app.promo.port",smtp::getLocalPort);
    }
    @org.junit.jupiter.api.AfterAll static void close() throws IOException { if (smtp!=null) smtp.close(); }

    private String body(jakarta.mail.Part part,String type) throws Exception {
        if (part.isMimeType(type)) return part.getContent().toString();
        if (part.getContent() instanceof jakarta.mail.Multipart multi) {
            for (int i=0;i<multi.getCount();i++) {
                String value=body(multi.getBodyPart(i),type);
                if (!value.isEmpty()) return value;
            }
        }
        return "";
    }
    private MimeMessage relay(String code) throws Exception {
        try (var sock=smtp.accept()) {
            var in=new BufferedReader(new InputStreamReader(sock.getInputStream(),StandardCharsets.US_ASCII));
            var out=new PrintWriter(sock.getOutputStream(),true,StandardCharsets.US_ASCII);
            var bytes=new ByteArrayOutputStream();
            out.println("220 qa");
            String line;
            while ((line=in.readLine())!=null) {
                if (code.equals("AUTH") && line.startsWith("EHLO")) {
                    out.println("250-QA"); out.println("250 AUTH PLAIN"); continue;
                }
                if (code.equals("AUTH") && line.startsWith("AUTH")) { out.println("535 credentials refused"); continue; }
                if (line.startsWith("RCPT TO:") && code.matches("450|550")) {
                    out.println(code+" fixture"); continue;
                }
                if (line.equals("DATA")) {
                    out.println("354 qa");
                    while ((line=in.readLine())!=null && !line.equals(".")) bytes.write((line+"\r\n").getBytes(StandardCharsets.US_ASCII));
                    if (code.equals("TIMEOUT")) Thread.sleep(5500);
                    if (code.equals("UNKNOWN") || code.equals("TIMEOUT")) break;
                }
                if ("QUIT".equals(line)) { out.println("221 bye"); break; }
                out.println("250 ok");
            }
            return new MimeMessage(Session.getInstance(new Properties()),new ByteArrayInputStream(bytes.toByteArray()));
        }
    }
    private String taoBanEmail(TaiKhoan admin,TaiKhoan customer) {
        String ma=UUID.randomUUID().toString();
        jdbc.sql("INSERT INTO chien_dich_thong_bao(ma_chien_dich,ma_admin,tieu_de,noi_dung,duong_dan,kieu_nguoi_nhan,ngay_tao,kenh) VALUES(?,?,'QA','QA','/products','SELECTED',TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),'EMAIL')")
            .params(ma,admin.id()).update();
        jdbc.sql("UPDATE chien_dich_thong_bao SET hieu_luc_den=TIMESTAMPADD(DAY,1,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))) WHERE ma_chien_dich=?").param(ma).update();
        jdbc.sql("INSERT INTO thu_quang_cao(ma_chien_dich,ma_nguoi_dung,email_bam,thu_lai) SELECT ?,ma_nguoi_dung,SHA2(LOWER(email),256),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) FROM nguoi_dung WHERE ma_nguoi_dung=?")
            .params(ma,customer.id()).update();
        return ma;
    }
    @Test void nangCapV16KhongBatConsentCu() throws Exception {
        String source=System.getenv("DB_URL");
        String schema="upgrade_qa_"+UUID.randomUUID().toString().replace("-","");
        jdbc.sql("CREATE DATABASE "+schema+" CHARACTER SET utf8mb4").update();
        String dest=source.substring(0,source.lastIndexOf('/')+1)+schema;
        var config=org.flywaydb.core.Flyway.configure().dataSource(dest,System.getenv("DB_USER"),System.getenv("DB_PASSWORD"));
        assertThat(config.target("16").load().migrate().migrationsExecuted).isEqualTo(16);
        try (var conn=java.sql.DriverManager.getConnection(dest,System.getenv("DB_USER"),System.getenv("DB_PASSWORD"));
             var stmt=conn.createStatement()) {
            stmt.executeUpdate("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro,ngay_xac_minh_email) VALUES('legacy@example.invalid','fixture','QA','CUSTOMER',TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))");
            assertThat(config.target("latest").load().migrate().migrationsExecuted).isEqualTo(4);
            assertThat(config.load().migrate().migrationsExecuted).isZero();
            try (var rows=stmt.executeQuery("SELECT (SELECT COUNT(*) FROM nguoi_dung), (SELECT COUNT(*) FROM tuy_chon_thu),(SELECT COUNT(*) FROM thu_quang_cao)")) {
                rows.next(); assertThat(rows.getInt(1)).isOne(); assertThat(rows.getInt(2)).isZero(); assertThat(rows.getInt(3)).isZero();
            }
        }
    }

    @Test void backupCanAllowlistVaCsrf() throws Exception {
        var a=taiKhoan("ADMIN"); var c=taiKhoan("CUSTOMER");
        mvc.perform(get("/admin/backups/"+UUID.randomUUID()+"/download").session(a.session())).andExpect(status().isNotFound());
        mvc.perform(post("/admin/backups").session(a.session()).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/admin/backups").session(a.session())).andExpect(status().isForbidden());
        mvc.perform(get("/admin/backups").session(c.session())).andExpect(status().isForbidden());
        mvc.perform(post("/admin/backups/"+UUID.randomUUID()+"/verify").session(a.session()).with(csrf())).andExpect(status().isForbidden());
        assertThat(jdbc.sql("SELECT COUNT(*) FROM tac_vu_sao_luu WHERE ma_admin=?").param(a.id()).query(Long.class).single()).isZero();
        String job=UUID.randomUUID().toString();
        jdbc.sql("INSERT INTO tac_vu_sao_luu(ma,ma_admin,ngay_tao,cap_nhat,trang_thai) VALUES(?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 HOUR,'RUNNING')")
            .params(job,a.id()).update();
        assertThat(saoLuu.ghiNhanGianDoan()).isOne();
        assertThat(saoLuu.ghiNhanGianDoan()).isZero();
        assertThat(jdbc.sql("SELECT trang_thai FROM tac_vu_sao_luu WHERE ma=?").param(job).query(String.class).single()).isEqualTo("FAILED");
    }

    @Test void hanMucVaTuChoiXacThucSmtp() throws Exception {
        var a=taiKhoan("ADMIN"); var c=taiKhoan("CUSTOMER");
        jdbc.sql("UPDATE nguoi_dung SET ngay_xac_minh_email=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma_nguoi_dung=?").param(c.id()).update();
        thu.tuyChon(c.id(),true,"ACCOUNT");
        String ma=taoBanEmail(a,c);
        var local=new org.springframework.mock.env.MockEnvironment()
            .withProperty("app.promo.enabled","true").withProperty("app.promo.host","127.0.0.1")
            .withProperty("app.promo.public-url","http://127.0.0.1").withProperty("app.promo.port",""+smtp.getLocalPort())
            .withProperty("app.promo.qa-auth","true").withProperty("app.promo.password",UUID.randomUUID().toString())
            .withProperty("app.promo.daily-limit","0").withProperty("app.promo.batch-size","1");
        local.setActiveProfiles("qa");
        var fixture=new GuiThuQuangCao_Worker(jdbc,tx,local,thu);
        fixture.xuLy();
        assertThat(jdbc.sql("SELECT lan_thu FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(Integer.class).single()).isZero();
        local.setProperty("app.promo.daily-limit","50");
        local.setProperty("app.promo.rate-limit","0");
        fixture.xuLy();
        assertThat(jdbc.sql("SELECT lan_thu FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(Integer.class).single()).isZero();
        local.setProperty("app.promo.rate-limit","5");
        try (var pool=Executors.newSingleThreadExecutor()) {
            var server=pool.submit(()->relay("AUTH")); fixture.xuLy(); server.get(10,TimeUnit.SECONDS);
        }
        assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(String.class).single()).isEqualTo("FAILED");
        jdbc.sql("UPDATE lan_gui_quang_cao SET bat_dau=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 2 DAY").update();
    }
    @Test void chienDichVoucherChiGuiNhomDaChon() throws Exception {
        var a=taiKhoan("ADMIN"); var c=taiKhoan("CUSTOMER"); var khac=taiKhoan("CUSTOMER");
        jdbc.sql("UPDATE nguoi_dung SET ngay_xac_minh_email=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma_nguoi_dung IN (:ids)").param("ids",List.of(c.id(),khac.id())).update();
        for (long id:List.of(c.id(),khac.id())) thu.tuyChon(id,true,"ACCOUNT");
        long voucher=jdbc.sql("""
            INSERT INTO phieu_giam_gia(ma_ap_dung,loai_giam_gia,gia_tri_giam,gioi_han_su_dung,bat_dau_luc,ket_thuc_luc,dang_hoat_dong)
            VALUES(?,'FIXED',1000,10,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))+INTERVAL 1 DAY,TRUE) RETURNING ma_phieu_giam_gia
            """).param("QA"+UUID.randomUUID()).query(Long.class).single();
        jdbc.sql("INSERT INTO pham_vi_phieu_nguoi_dung VALUES(?,?)").params(voucher,c.id()).update();
        String draft=mvc.perform(post("/admin/notifications").with(csrf()).session(a.session()).param("maPhieu",""+voucher).param("kenh","EMAIL")
            .param("tieuDe","QA").param("noiDung","QA").param("duongDan","/products").param("kieuNguoiNhan","ALL_ACTIVE"))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        mvc.perform(post(draft+"/send").with(csrf()).session(a.session()).param("phienBan","no-preview")).andExpect(flash().attributeExists("error"));
        var trang=(ThongBaoKhuyenMai_Service.XemTruoc)mvc.perform(get(draft).session(a.session())).andExpect(status().isOk())
            .andReturn().getModelAndView().getModel().get("trang");
        assertThat(trang.soEmail()).isOne();
        mvc.perform(post(draft+"/send").with(csrf()).session(a.session()).param("phienBan",trang.phienBan())).andExpect(flash().attributeExists("error"));
        mvc.perform(post(draft+"/send").with(csrf()).session(a.session()).param("phienBan",trang.phienBan()).param("tatCa","true"))
            .andExpect(flash().attributeExists("message"));
        String ma=draft.substring(draft.lastIndexOf('/')+1);
        assertThat(jdbc.sql("SELECT ma_nguoi_dung FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(Long.class).list()).containsExactly(c.id());
        assertThat(jdbc.sql("SELECT COUNT(*) FROM thong_bao_nguoi_dung WHERE ma_chien_dich=?").param(ma).query(Long.class).single()).isZero();
        mvc.perform(post(draft+"/cancel-email").with(csrf()).session(a.session())).andExpect(status().is3xxRedirection());
    }
    @Test void retryHanMucVaMatPhanHoi() throws Exception {
        var a=taiKhoan("ADMIN");
        for (String code : List.of("450","550","UNKNOWN","TIMEOUT")) {
            var c=taiKhoan("CUSTOMER");
            jdbc.sql("UPDATE nguoi_dung SET ngay_xac_minh_email=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma_nguoi_dung=?").param(c.id()).update();
            thu.tuyChon(c.id(),true,"ACCOUNT");
            String ma=taoBanEmail(a,c);
            try (var pool=Executors.newSingleThreadExecutor()) {
                var server=pool.submit(()->relay(code));
                worker.xuLy();
                server.get(10,TimeUnit.SECONDS);
            }
            String expected=switch(code) { case "450" -> "RETRY_PENDING"; case "550" -> "FAILED"; default -> "UNKNOWN"; };
            assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(String.class).single()).isEqualTo(expected);
            if (code.equals("450")) {
                jdbc.sql("UPDATE thu_quang_cao SET thu_lai=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma_chien_dich=?").param(ma).update();
                try (var pool=Executors.newSingleThreadExecutor()) {
                    var server=pool.submit(()->relay("250")); worker.xuLy(); server.get(10,TimeUnit.SECONDS);
                }
                assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(String.class).single()).isEqualTo("ACCEPTED_BY_SMTP");
            }
            jdbc.sql("UPDATE lan_gui_quang_cao SET bat_dau=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 2 DAY").update();
        }
        var c=taiKhoan("CUSTOMER");
        String ma=taoBanEmail(a,c);
        jdbc.sql("UPDATE thu_quang_cao SET trang_thai='PROCESSING',bat_dau=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 6 MINUTE WHERE ma_chien_dich=?").param(ma).update();
        worker.xuLy();
        assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(ma).query(String.class).single()).isEqualTo("UNKNOWN");
    }
    @Test void xacNhanGuiThuVaHopThuTheoChu() throws Exception {
        var a=taiKhoan("ADMIN"); var c=taiKhoan("CUSTOMER"); var other=taiKhoan("CUSTOMER");
        var ids=List.of(a.id(),c.id(),other.id());
        assertThat(thu.duDieuKien(ids)).isEmpty();
        thu.tuyChon(c.id(),true,"ACCOUNT");
        assertThat(thu.duDieuKien(ids)).isEmpty();
        jdbc.sql("UPDATE nguoi_dung SET ngay_xac_minh_email=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma_nguoi_dung IN (:ids)").param("ids",ids).update();
        assertThat(thu.duDieuKien(ids)).containsExactly(c.id());
        jdbc.sql("INSERT INTO chan_thu_quang_cao SELECT SHA2(LOWER(email),256) FROM nguoi_dung WHERE ma_nguoi_dung=?").param(c.id()).update();
        assertThat(thu.duDieuKien(ids)).isEmpty();
        jdbc.sql("DELETE FROM chan_thu_quang_cao WHERE email_bam=(SELECT SHA2(LOWER(email),256) FROM nguoi_dung WHERE ma_nguoi_dung=?)").param(c.id()).update();
        assertThat(ThuQuangCao_Service.emailHopLe("invalid")).isFalse();
        jdbc.sql("UPDATE nguoi_dung SET kich_hoat=FALSE WHERE ma_nguoi_dung=?").param(c.id()).update();
        assertThat(thu.duDieuKien(ids)).isEmpty();
        jdbc.sql("UPDATE nguoi_dung SET kich_hoat=TRUE WHERE ma_nguoi_dung=?").param(c.id()).update();
        var sku=taoSku();
        String dich="/products/"+sku.slug();
        var draft=mvc.perform(post("/admin/notifications").session(a.session()).with(csrf()).param("tieuDe","Kiểm thử")
            .param("noiDung","Nội dung QA").param("duongDan",dich).param("kenh","BOTH").param("hieuLucTu","2026-01-01T00:00").param("hieuLucDen","2099-12-31T23:59")
            .param("kieuNguoiNhan","SELECTED").param("danhSachMa",Long.toString(c.id())))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        var view=(ThongBaoKhuyenMai_Service.XemTruoc)mvc.perform(get(draft).session(a.session())).andExpect(status().isOk())
            .andReturn().getModelAndView().getModel().get("trang");
        assertThat(view.soEmail()).isOne();
        for (int i=0;i<2;i++) mvc.perform(post(draft+"/send").session(a.session()).with(csrf())
            .param("phienBan",view.phienBan())).andExpect(status().is3xxRedirection());
        String campaign=draft.substring(draft.lastIndexOf('/')+1);
        String inbox="/account/notifications/"+campaign;
        mvc.perform(get(inbox).session(c.session())).andExpect(status().isOk());
        mvc.perform(get(inbox+"/open").session(c.session())).andExpect(redirectedUrl(dich));
        mvc.perform(post(inbox+"/read").session(other.session()).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(get(inbox).session(other.session())).andExpect(status().isNotFound());
        mvc.perform(post(inbox+"/read").session(c.session()).with(csrf())).andExpect(status().is3xxRedirection());
        try (var pool=Executors.newSingleThreadExecutor()) {
            var mail=pool.submit(()->relay("250"));
            worker.xuLy();
            assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(campaign).query(String.class).list()).containsExactly("ACCEPTED_BY_SMTP");
            var mime=mail.get(15,TimeUnit.SECONDS);
            assertThat(mime.getSubject()).isEqualTo("[QC] Kiểm thử");
            assertThat(mime.getAllRecipients()).hasSize(1);
            assertThat(mime.getAllRecipients()[0].toString()).isEqualTo(jdbc.sql("SELECT email FROM nguoi_dung WHERE ma_nguoi_dung=?").param(c.id()).query(String.class).single());
            String plain=body(mime,"text/plain");
            String html=body(mime,"text/html");
            assertThat(html).contains("Xem ưu đãi","/products","Hủy nhận quảng cáo");
            var matcher=java.util.regex.Pattern.compile("/promo/unsubscribe#([a-zA-Z0-9_-]{43})").matcher(plain);
            assertThat(matcher.find()).isTrue();
            String second=taoBanEmail(a,c);
            mvc.perform(post("/promo/unsubscribe").with(csrf()).param("token",matcher.group(1))).andExpect(status().isOk());
            assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(second).query(String.class).single()).isEqualTo("CANCELLED");
        }
        assertThat(jdbc.sql("SELECT trang_thai FROM thu_quang_cao WHERE ma_chien_dich=?").param(campaign).query(String.class).list()).containsExactly("ACCEPTED_BY_SMTP");
        assertThat(thu.duDieuKien(ids)).isEmpty();
        assertThat(jdbc.sql("SELECT dong_y FROM tuy_chon_thu WHERE ma_nguoi_dung=?").param(c.id()).query(Boolean.class).single()).isFalse();
        assertThat(thu.duDieuKien(ids)).isEmpty();
    }
}
