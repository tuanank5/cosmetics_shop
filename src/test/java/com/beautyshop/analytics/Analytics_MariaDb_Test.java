package com.beautyshop.analytics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.beautyshop.analytics.Analytics_Adapter.Loai;
import com.beautyshop.analytics.Analytics_Adapter.TinHieu;
import com.beautyshop.analytics.Analytics_Adapter.Tuyen;
import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"app.analytics.flush-ms=3600000", "app.analytics.cleanup-ms=3600000"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
class Analytics_MariaDb_Test {
    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired Analytics_Service analytics;
    @Autowired PasswordEncoder encoder;
    @org.springframework.boot.test.web.server.LocalServerPort int port;

    @Test
    @EnabledIfEnvironmentVariable(named="MASTER_ANALYTICS_BROWSER",matches="true")
    void browserConsentResponsiveAndRestart() throws Exception {
        var process=new ProcessBuilder("node","docs/qa/BEAUTYSHOP-MASTER-UPGRADE/analytics-browser.mjs","http://127.0.0.1:"+port)
            .redirectErrorStream(true).redirectOutput(java.nio.file.Path.of("docs/qa",System.getenv().getOrDefault("MASTER_QA_TASK","BEAUTYSHOP-MASTER-UPGRADE"),"analytics-browser.log").toFile()).start();
        try {
            assertThat(process.waitFor(90,java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).isZero();
        } finally { if(process.isAlive())process.destroyForcibly(); }
    }

    @Test
    void consentExpiredOrWithdrawnInAnotherTabNeedsNewChoice() throws Exception {
        var consent=chon("on");
        mvc.perform(get("/analytics/privacy").cookie(consent)).andExpect(model().attribute("analyticsChoice","on"));
        jdbc.sql("UPDATE lua_chon_phan_tich SET ngay_het_han=UTC_TIMESTAMP()-INTERVAL 1 SECOND WHERE ma_lua_chon=?")
            .param(bam(consent)).update();
        mvc.perform(get("/analytics/privacy").cookie(consent)).andExpect(model().attribute("analyticsChoice","unknown"));
        mvc.perform(post("/analytics/consent").with(csrf()).cookie(consent).param("choice","on").param("returnTo","/products"))
            .andExpect(redirectedUrl("/products")).andExpect(cookie().exists(Analytics_Adapter.COOKIE));
        var active=chon("on");
        mvc.perform(post("/analytics/consent").with(csrf()).cookie(active).param("choice","off")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/analytics/events/ai").with(csrf()).cookie(active)).andExpect(status().isUnauthorized());
        mvc.perform(get("/analytics/privacy").cookie(active)).andExpect(model().attribute("analyticsChoice","unknown"));
        mvc.perform(get("/analytics/privacy").cookie(new Cookie(Analytics_Adapter.COOKIE,"broken")))
            .andExpect(model().attribute("analyticsChoice","unknown"));
    }

    @Test
    void guestDongYTuChoiRutLaiVaKhongGhiCauTimKiem() throws Exception {
        mvc.perform(get("/products")).andExpect(status().isOk())
            .andExpect(content().string(containsString("Từ chối đo lường")));
        var off = chon("off");
        assertThat(off.getValue()).isEqualTo("off");
        mvc.perform(get("/analytics/privacy").cookie(off)).andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(content().string(containsString("Lựa chọn hiện tại là từ chối.")));
        mvc.perform(get("/products").cookie(off)).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("data-analytics-widgets"))));
        var consent = chon("on");
        assertThat(consent.isHttpOnly()).isTrue();
        assertThat(consent.getMaxAge()).isEqualTo(30 * 24 * 60 * 60);
        assertThat(loai(consent)).isEmpty();
        mvc.perform(get("/products").cookie(consent).param("q", "test-personal@example.invalid"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("data-analytics-widgets")));
        analytics.ghiLo();
        assertThat(loai(consent)).containsExactlyInAnyOrder("page_view", "search_performed");
        assertThat(jdbc.sql("SELECT DISTINCT tuyen FROM su_kien_phan_tich WHERE ma_lua_chon = ?")
            .param(bam(consent)).query(String.class).list()).containsExactly("catalog");

        mvc.perform(get("/").cookie(consent)).andExpect(status().isOk());
        mvc.perform(post("/analytics/consent").with(csrf()).cookie(consent).param("choice", "off"))
            .andExpect(redirectedUrl("/analytics/privacy#analytics")).andExpect(cookie().value(Analytics_Adapter.COOKIE, "off"));
        analytics.ghiLo();
        assertThat(loai(consent)).isEmpty();
    }

    @Test
    void endpointChiNhanMoTienIchKhongNhanIdHoacDuLieuNhayCam() throws Exception {
        var consent = chon("on");
        var admin = taiKhoan("ADMIN");
        String url = "/analytics/events/ai";
        mvc.perform(post(url).with(csrf())).andExpect(status().isUnauthorized());
        mvc.perform(post(url).with(csrf()).cookie(new Cookie(Analytics_Adapter.COOKIE, UUID.randomUUID().toString())))
            .andExpect(status().isUnauthorized());
        mvc.perform(post(url).cookie(consent)).andExpect(status().isForbidden());
        mvc.perform(post(url).with(csrf()).session(admin.phien()).cookie(consent)).andExpect(status().isForbidden());
        mvc.perform(post(url).with(csrf()).cookie(consent).header("Sec-Fetch-Site", "cross-site"))
            .andExpect(status().isForbidden());
        mvc.perform(post(url + "?userId=42").with(csrf()).cookie(consent)).andExpect(status().isBadRequest());
        mvc.perform(post(url).with(csrf().asHeader()).cookie(consent).contentType("application/json")
                .content("{\"rawIp\":\"203.0.113.42\",\"otp\":\"123456\",\"userId\":42}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/analytics/events/order_completed").with(csrf()).cookie(consent)).andExpect(status().isNotFound());

        mvc.perform(post(url).with(csrf().asHeader()).cookie(consent)).andExpect(status().isAccepted());
        mvc.perform(post("/analytics/events/support").with(csrf().asHeader()).cookie(consent)).andExpect(status().isAccepted());
        analytics.ghiLo();
        assertThat(loai(consent)).containsExactlyInAnyOrder("ai_chat_opened", "support_chat_opened");
    }

    @Test
    void gioiHanSpamVaXoaKhiHetHan() throws Exception {
        var consent = chon("on");
        var ma = UUID.fromString(consent.getValue());
        var tin = new TinHieu(Loai.page_view, Tuyen.home);
        for (int i = 0; i < 320; i++) analytics.xepHang(ma, tin);
        for (int i = 0; i < 3; i++) analytics.ghiLo();
        var theoPhien = jdbc.sql("SELECT COUNT(*) FROM su_kien_phan_tich WHERE ma_lua_chon = ? GROUP BY ma_phien")
            .param(bam(consent)).query(Long.class).list();
        assertThat(theoPhien).contains(120L).allMatch(dem -> dem <= 120);
        int daGhi = loai(consent).size();
        jdbc.sql("UPDATE su_kien_phan_tich SET thoi_diem = UTC_TIMESTAMP(6) - INTERVAL 31 DAY WHERE ma_lua_chon = ?")
            .param(bam(consent)).update();
        jdbc.sql("UPDATE lua_chon_phan_tich SET ngay_het_han = UTC_TIMESTAMP(6) - INTERVAL 1 SECOND WHERE ma_lua_chon = ?")
            .param(bam(consent)).update();
        analytics.xepHang(ma, tin);
        analytics.ghiLo();
        assertThat(loai(consent)).hasSize(daGhi);
        analytics.donHetHan();
        assertThat(loai(consent)).isEmpty();
        assertThat(analytics.conDongY(ma)).isFalse();
    }

    @Test
    void checkoutCodXacMinhChuVaTrangThaiDonChongTrungVaDashboard() throws Exception {
        var owner = taiKhoan("CUSTOMER");
        var other = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        var consent = chon("on");
        var authSai = chon("on");
        var ma = UUID.fromString(consent.getValue());
        long diaChi = jdbc.sql("""
            INSERT INTO dia_chi_nguoi_dung (ma_nguoi_dung, ten_nguoi_nhan, so_dien_thoai, dia_chi_chi_tiet, la_mac_dinh)
            VALUES (?, 'Fixture', '0000000000', 'Fixture', TRUE) RETURNING ma_dia_chi
            """).param(owner.id()).query(Long.class).single();
        var sku = taoSku();
        mvc.perform(get("/products/" + sku.slug()).session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        String wish = "/account/wishlist/" + sku.sanPham();
        mvc.perform(post(wish).session(owner.phien()).cookie(consent).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(post(wish + "/delete").session(owner.phien()).cookie(consent).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(post("/cart/items").session(owner.phien()).cookie(consent).with(csrf())
                .param("variant", Long.toString(sku.id()))).andExpect(redirectedUrl("/cart"));
        mvc.perform(post("/cart/items/" + sku.id() + "/quantity").session(owner.phien()).cookie(consent).with(csrf())
                .param("quantity", "0")).andExpect(redirectedUrl("/cart"));
        mvc.perform(post("/cart/items").session(owner.phien()).cookie(consent).with(csrf())
                .param("variant", Long.toString(sku.id()))).andExpect(redirectedUrl("/cart"));
        mvc.perform(get("/checkout").session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        String voucher = UUID.randomUUID().toString();
        jdbc.sql("""
            INSERT INTO phieu_giam_gia (ma_ap_dung, loai_giam_gia, gia_tri_giam, gioi_han_su_dung, bat_dau_luc, ket_thuc_luc)
            VALUES (?, 'FIXED', 10000, 10, UTC_TIMESTAMP() - INTERVAL 1 DAY, UTC_TIMESTAMP() + INTERVAL 1 DAY)
            """).param(voucher).update();
        mvc.perform(post("/checkout/quote").session(owner.phien()).cookie(consent).with(csrf())
                .param("addressId", Long.toString(diaChi)).param("voucher", UUID.randomUUID().toString()))
            .andExpect(model().attribute("baoGiaHopLe", false));
        var quote = mvc.perform(post("/checkout/quote").session(owner.phien()).cookie(consent).with(csrf())
                .param("addressId", Long.toString(diaChi)).param("voucher", voucher)).andExpect(status().isOk())
            .andExpect(model().attribute("baoGiaHopLe", true)).andReturn().getModelAndView().getModel().get("maBaoGia");
        var redirect = mvc.perform(post("/checkout").session(owner.phien()).cookie(consent).with(csrf())
                .param("payment", "COD").param("addressId", Long.toString(diaChi)).param("voucher", voucher)
                .param("maBaoGia", quote.toString()))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(redirect).startsWith("/orders/");
        long don = Long.parseLong(redirect.substring("/orders/".length()));

        analytics.xepHang(UUID.fromString(authSai.getValue()), new TinHieu(Loai.order_completed, Tuyen.order, null, null, don, other.id()));
        analytics.ghiLo();
        assertThat(loai(authSai)).isEmpty();
        for (int i = 0; i < 2; i++) analytics.xepHang(ma, new TinHieu(Loai.order_completed, Tuyen.order, null, null, don, owner.id()));
        analytics.ghiLo();
        assertThat(loai(consent)).contains("page_view", "product_view", "add_to_cart", "remove_from_cart",
            "wishlist_add", "wishlist_remove", "checkout_start", "order_completed");
        assertThat(loai(consent).stream().filter("order_completed"::equals).count()).isEqualTo(1);
        assertThat(loai(consent).stream().filter("voucher_selected"::equals).count()).isEqualTo(1);
        mvc.perform(get("/checkout").session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        analytics.ghiLo();
        assertThat(loai(consent).stream().filter("checkout_start"::equals).count()).isEqualTo(1);

        mvc.perform(get("/admin/analytics")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get("/admin/analytics").session(other.phien())).andExpect(status().isForbidden());
        mvc.perform(get("/admin/analytics").session(admin.phien())).andExpect(status().isOk())
            .andExpect(content().string(containsString("data-analytics-daily")))
            .andExpect(content().string(containsString("data-analytics-funnel")));
        String ngayRong = LocalDate.now().minusDays(3).toString();
        mvc.perform(get("/admin/analytics").session(admin.phien()).param("from", ngayRong).param("to", ngayRong))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Chưa có dữ liệu đo lường trong kỳ.")));
    }

    @Test
    void momoChiDemThanhToanDaXacNhanVaKhopTien() throws Exception {
        var owner = taiKhoan("CUSTOMER");
        var consent = chon("on");
        long don = jdbc.sql("""
            INSERT INTO don_hang (ma_don_hang_hien_thi, ma_nguoi_dung, ten_nguoi_nhan, sdt_nguoi_nhan, dia_chi_khi_dat,
                tam_tinh, tong_thanh_toan, trang_thai, phuong_thuc_thanh_toan, ngay_tao)
            VALUES (?, ?, 'Fixture', '0', 'Fixture', 100000, 100000, 'PENDING_PAYMENT', 'MOMO', UTC_TIMESTAMP(6))
            RETURNING ma_don_hang
            """).params(UUID.randomUUID().toString(), owner.id()).query(Long.class).single();
        String url = "/orders/" + don;
        mvc.perform(get(url).session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        analytics.ghiLo();
        assertThat(loai(consent)).doesNotContain("order_completed");

        jdbc.sql("UPDATE don_hang SET trang_thai = 'PENDING_CONFIRMATION' WHERE ma_don_hang = ?").param(don).update();
        jdbc.sql("""
            INSERT INTO lan_thanh_toan (ma_don_hang, ma_yeu_cau, ma_giao_dich_cong, cong_thanh_toan,
                so_tien, trang_thai, ngay_tao, ngay_thanh_toan)
            VALUES (?, ?, ?, 'MOMO', 95000, 'PAID', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6))
            """).params(don, UUID.randomUUID().toString(), UUID.randomUUID().toString()).update();
        mvc.perform(get(url).session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        analytics.ghiLo();
        assertThat(loai(consent)).doesNotContain("order_completed");

        jdbc.sql("UPDATE lan_thanh_toan SET so_tien = 100000 WHERE ma_don_hang = ?").param(don).update();
        mvc.perform(get(url).session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        mvc.perform(get(url).session(owner.phien()).cookie(consent)).andExpect(status().isOk());
        analytics.ghiLo();
        assertThat(loai(consent).stream().filter("order_completed"::equals).count()).isEqualTo(1);
    }

    private Cookie chon(String choice) throws Exception {
        return mvc.perform(post("/analytics/consent").with(csrf()).param("choice", choice))
            .andExpect(redirectedUrl("/analytics/privacy#analytics")).andReturn().getResponse().getCookie(Analytics_Adapter.COOKIE);
    }

    private String bam(Cookie cookie) { return Analytics_Service.bam(UUID.fromString(cookie.getValue())); }

    private List<String> loai(Cookie cookie) {
        return jdbc.sql("SELECT loai FROM su_kien_phan_tich WHERE ma_lua_chon = ?")
            .param(bam(cookie)).query(String.class).list();
    }

    private TaiKhoan taiKhoan(String vaiTro) throws Exception {
        String email = UUID.randomUUID() + "@example.invalid";
        String password = UUID.randomUUID().toString();
        long id = jdbc.sql("""
            INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro)
            VALUES (?, ?, 'Fixture', ?) RETURNING ma_nguoi_dung
            """).params(email, encoder.encode(password), vaiTro).query(Long.class).single();
        var session = (MockHttpSession) mvc.perform(post("/login").with(csrf()).param("username", email).param("password", password))
            .andExpect(authenticated().withRoles(vaiTro)).andReturn().getRequest().getSession(false);
        return new TaiKhoan(id, session);
    }

    private Sku taoSku() {
        String slug = UUID.randomUUID().toString();
        long dm = jdbc.sql("INSERT INTO danh_muc (ten_danh_muc, duong_dan) VALUES ('Fixture', ?) RETURNING ma_danh_muc")
            .param(slug).query(Long.class).single();
        long th = jdbc.sql("INSERT INTO thuong_hieu (ten_thuong_hieu, duong_dan) VALUES ('Fixture', ?) RETURNING ma_thuong_hieu")
            .param(slug).query(Long.class).single();
        long sp = jdbc.sql("""
            INSERT INTO san_pham (ma_danh_muc, ma_thuong_hieu, ten_san_pham, duong_dan)
            VALUES (?, ?, 'Fixture', ?) RETURNING ma_san_pham
            """).params(dm, th, slug).query(Long.class).single();
        long sku = jdbc.sql("""
            INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho)
            VALUES (?, ?, 'Fixture', 100000, 10) RETURNING ma_bien_the
            """).params(sp, slug).query(Long.class).single();
        return new Sku(sku, sp, slug);
    }

    record TaiKhoan(long id, MockHttpSession phien) {}
    record Sku(long id, long sanPham, String slug) {}
}
