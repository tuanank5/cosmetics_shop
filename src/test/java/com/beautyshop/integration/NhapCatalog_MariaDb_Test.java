package com.beautyshop.integration;

import com.beautyshop.dto.NhapCatalog_Dto.BanNhap;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static com.beautyshop.fixture.CatalogWorkbook_Fixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "app.ai.enabled=false", "app.ai.index-initial-delay=3600000", "server.address=127.0.0.1"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "IMPORT08_MARIADB_TEST", matches = "true")
@QuanTriFixture
class NhapCatalog_MariaDb_Test {
    private static final String ROOT = "/admin/catalog/products/import";
    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired UserDetailsService users;
    @Autowired PasswordEncoder encoder;
    @LocalServerPort int port;

    @Test
    void motSanPhamMotSkuChiGhiSauXacNhanVaMuaCod() throws Exception {
        var fixture = fixture();
        String slug = "son-viet-" + fixture.hau();
        byte[] bytes = tao(List.<Object[]>of(sp("p", "=Son Việt " + fixture.hau(), fixture.dm(), fixture.th())),
            List.<Object[]>of(bt("p", "v", "185.000,00 ₫")));
        var truoc = xemTruoc(bytes);
        assertThat(truoc.ban().hopLe()).isTrue();
        assertThat(count("SELECT COUNT(*) FROM san_pham WHERE duong_dan=?", slug)).isZero();
        assertThat(count("SELECT COUNT(*) FROM dong_bo_tri_thuc WHERE slug=?", slug)).isZero();
        assertThat(count("SELECT COUNT(*) FROM bien_nhan_nhap_catalog WHERE ma_yeu_cau=?", truoc.ban().id().toString())).isZero();
        mvc.perform(get(ROOT + "/reports/" + truoc.ban().id()).session(truoc.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("'=Son Việt")));

        String dich = xacNhan(truoc);
        mvc.perform(get(dich).session(truoc.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("Đã tạo 1 sản phẩm và 1 biến thể")));
        mvc.perform(get(dich + "/report")).andExpect(status().isOk()).andExpect(header().exists("Content-Disposition"));
        String emailAdminKhac = UUID.randomUUID() + "@example.invalid";
        jdbc.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,'fixture','Fixture','ADMIN')")
            .param(emailAdminKhac).update();
        var adminKhac = users.loadUserByUsername(emailAdminKhac);
        mvc.perform(get(dich).with(user(adminKhac))).andExpect(status().isNotFound());
        mvc.perform(get(dich + "/report").with(user(adminKhac))).andExpect(status().isNotFound());
        assertThat(xacNhan(truoc)).isEqualTo(dich);
        var lap = xemTruoc(bytes);
        assertThat(lap.ban().daNhap()).isTrue();
        assertThat(lap.ban().hopLe()).isFalse();
        assertThat(lap.ban().bienNhan()).isEqualTo(truoc.ban().id());
        assertThat(count("SELECT COUNT(*) FROM bien_nhan_nhap_catalog WHERE bam_tap_tin=?", truoc.ban().bam())).isEqualTo(1);
        assertThat(count("SELECT COUNT(*) FROM dong_bo_tri_thuc WHERE slug=? AND trang_thai='PENDING'", slug)).isEqualTo(1);
        assertThat(count("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE correlation_id=? AND ket_qua='SUCCESS' AND loai_doi_tuong='IMPORT_CATALOG'",
            truoc.ban().id().toString())).isEqualTo(1);

        var sku = jdbc.sql("""
            SELECT b.ma_bien_the, b.sku, s.ma_hien_thi, b.gia_ban, b.so_luong_trong_kho, b.url_hinh_anh, s.url_anh_dai_dien
            FROM bien_the_san_pham b JOIN san_pham s USING(ma_san_pham) WHERE s.duong_dan=?
            """).param(slug).query((rs, row) -> {
                assertThat(rs.getString(2)).isEqualTo(rs.getString(3) + "-BT001");
                assertThat(rs.getBigDecimal(4)).isEqualByComparingTo(new BigDecimal("185000"));
                assertThat(rs.getInt(5)).isEqualTo(6);
                assertThat(rs.getString(6)).isNull();
                assertThat(rs.getString(7)).isNull();
                return rs.getLong(1);
            }).single();
        mvc.perform(get("/products/" + slug).with(anonymous())).andExpect(status().isOk())
            .andExpect(content().string(containsString("185.000 ₫")));
        muaCod(sku);
        assertThat(count("SELECT so_luong_trong_kho FROM bien_the_san_pham WHERE ma_bien_the=?", sku)).isEqualTo(5);
        assertThat(count("SELECT COUNT(*) FROM chi_tiet_don_hang WHERE ma_bien_the=?", sku)).isEqualTo(1);
    }

    @Test
    void loMuoiSanPhamMuoiLamSkuVaHaiLanXacNhanCungLuc() throws Exception {
        var fixture = fixture();
        var sanPham = new ArrayList<Object[]>();
        var bienThe = new ArrayList<Object[]>();
        for (int i = 1; i <= 10; i++) {
            sanPham.add(sp("p" + i, "Kem nhập " + fixture.hau() + " " + i, fixture.dm(), fixture.th()));
            bienThe.add(bt("p" + i, "v" + i, 135000));
            if (i <= 5) bienThe.add(bt("p" + i, "v-extra-" + i, 159000));
        }
        var truoc = xemTruoc(tao(sanPham, bienThe));
        assertThat(truoc.ban().hopLe()).isTrue();
        var actor = users.loadUserByUsername("audit-fixture@example.invalid");
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var jobs = new ArrayList<java.util.concurrent.Future<String>>();
            for (int i = 0; i < 2; i++) {
                jobs.add(pool.submit(() -> {
                    start.await();
                    return mvc.perform(post(ROOT + "/confirm").with(user(actor)).with(csrf()).session(truoc.session())
                        .param("id", truoc.ban().id().toString())).andExpect(status().is3xxRedirection())
                        .andReturn().getResponse().getRedirectedUrl();
                }));
            }
            start.countDown();
            for (var job : jobs) assertThat(job.get(25, TimeUnit.SECONDS)).isEqualTo(ROOT + "/results/" + truoc.ban().id());
        }
        assertThat(count("SELECT COUNT(*) FROM san_pham WHERE ma_danh_muc=?", fixture.dm())).isEqualTo(10);
        assertThat(count("""
            SELECT COUNT(*) FROM bien_the_san_pham b JOIN san_pham s USING(ma_san_pham) WHERE s.ma_danh_muc=?
            """, fixture.dm())).isEqualTo(15);
        assertThat(count("SELECT COUNT(*) FROM bien_nhan_nhap_catalog WHERE bam_tap_tin=?", truoc.ban().bam())).isEqualTo(1);
        assertThat(jdbc.sql("""
            SELECT b.sku FROM bien_the_san_pham b JOIN san_pham s USING(ma_san_pham) WHERE s.duong_dan=? ORDER BY b.sku
            """).param("kem-nhap-" + fixture.hau() + "-1").query(String.class).list())
            .hasSize(2).allMatch(s -> s.matches("SP[0-9]{8}-[0-9]+-BT00[12]"));
    }

    @Test
    void loiDongDanhMucThuongHieuRefVaCsrfChanXacNhan() throws Exception {
        var fixture = fixture();
        jdbc.sql("UPDATE thuong_hieu SET dang_hoat_dong=0 WHERE ma_thuong_hieu=?").param(fixture.th()).update();
        byte[] bytes = tao(List.of(sp("p", "Tên một " + fixture.hau(), 8_700_000, fixture.th()),
                sp("P", "Tên hai " + fixture.hau(), fixture.dm(), fixture.th())),
            List.of(bt("p", "v", 120000), bt("unknown", "V", 140000)));
        mvc.perform(multipart(ROOT + "/preview").file(tep(bytes))).andExpect(status().isForbidden());
        mvc.perform(multipart(ROOT + "/preview").file(tep(bytes)).with(csrf()).with(user("fixture").roles("CUSTOMER")))
            .andExpect(status().isForbidden());
        mvc.perform(get(ROOT + "/template").with(user("fixture").roles("CUSTOMER"))).andExpect(status().isForbidden());
        mvc.perform(get(ROOT + "/template")).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MIME));
        var truoc = xemTruoc(bytes);
        assertThat(truoc.ban().hopLe()).isFalse();
        assertThat(truoc.ban().baoCao()).hasSize(4);
        String loi = truoc.ban().baoCao().toString();
        assertThat(loi).contains("Danh mục không tồn tại", "Thương hiệu không tồn tại", "product_ref bị trùng", "variant_ref bị trùng");
        mvc.perform(post(ROOT + "/confirm").session(truoc.session()).param("id", truoc.ban().id().toString()))
            .andExpect(status().isForbidden());
        mvc.perform(post(ROOT + "/confirm").session(truoc.session()).with(csrf()).param("id", truoc.ban().id().toString()))
            .andExpect(status().isConflict());
        assertThat(count("SELECT COUNT(*) FROM san_pham WHERE ma_danh_muc=?", fixture.dm())).isZero();
        mvc.perform(get(ROOT + "/reports/" + truoc.ban().id()).session(new MockHttpSession())).andExpect(status().isNotFound());
        mvc.perform(get(ROOT + "/results/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void xungDotSauPreviewRollbackCaSpSkuBienNhanVaJob() throws Exception {
        var fixture = fixture();
        String tenMoi = "Kem một " + fixture.hau();
        String tenTrung = "Kem hai " + fixture.hau();
        var truoc = xemTruoc(tao(List.of(sp("p1", tenMoi, fixture.dm(), fixture.th()),
            sp("p2", tenTrung, fixture.dm(), fixture.th())), List.of(bt("p1", "v1", 120000), bt("p2", "v2", 130000))));
        assertThat(truoc.ban().hopLe()).isTrue();
        mvc.perform(post("/admin/catalog/products/new").with(csrf()).param("name", tenTrung)
                .param("slug", "kem-hai-" + fixture.hau()).param("categoryId", Long.toString(fixture.dm()))
                .param("brandId", Long.toString(fixture.th())).param("active", "true"))
            .andExpect(redirectedUrl("/admin/catalog/products"));
        assertThat(xacNhan(truoc)).isEqualTo(ROOT + "#catalog-import-preview");
        mvc.perform(get(ROOT).session(truoc.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("Lô nhập đã rollback")));
        mvc.perform(get(ROOT + "/reports/" + truoc.ban().id()).session(truoc.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("Đã hủy")));
        assertThat(count("SELECT COUNT(*) FROM san_pham WHERE duong_dan=?", "kem-mot-" + fixture.hau())).isZero();
        assertThat(count("SELECT COUNT(*) FROM dong_bo_tri_thuc WHERE slug=?", "kem-mot-" + fixture.hau())).isZero();
        assertThat(count("SELECT COUNT(*) FROM bien_nhan_nhap_catalog WHERE bam_tap_tin=?", truoc.ban().bam())).isZero();
        assertThat(count("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE correlation_id=? AND ket_qua='FAILED'",
            truoc.ban().id().toString())).isEqualTo(1);
        assertThat(count("""
            SELECT COUNT(*) FROM bien_the_san_pham b JOIN san_pham s USING(ma_san_pham) WHERE s.ma_danh_muc=?
            """, fixture.dm())).isZero();
        var xungDot = xemTruoc(tao(List.<Object[]>of(sp("p", tenTrung, fixture.dm(), fixture.th())),
            List.<Object[]>of(bt("p", "v", 120000))));
        assertThat(xungDot.ban().hopLe()).isFalse();
        assertThat(xungDot.ban().baoCao().getFirst().truoc()).contains("Đã tồn tại", tenTrung);
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "IMPORT08_PLAYWRIGHT", matches = ".+")
    void smokeTrinhDuyet1440Va390() throws Exception {
        var fixture = fixture();
        String email = UUID.randomUUID() + "@example.invalid";
        String pass = UUID.randomUUID().toString();
        jdbc.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,'Fixture','ADMIN')")
            .params(email, encoder.encode(pass)).update();
        var runner = new ProcessBuilder("node", "docs/qa/IMPORT-08/browser.cjs", "http://127.0.0.1:" + port);
        runner.environment().put("IMPORT08_QA_USER", email);
        runner.environment().put("IMPORT08_QA_PASS", pass);
        var hong = bt("son-mau", "hong-dat", 169000);
        hong[2] = "Hồng đất 30 ml";
        byte[] xlsx = tao(List.<Object[]>of(sp("son-mau", "Son hồng thử " + fixture.hau(), fixture.dm(), fixture.th())),
            List.of(hong, bt("son-mau", "do-gach", "199.000,00 ₫")));
        runner.environment().put("IMPORT08_QA_XLSX", java.util.Base64.getEncoder().encodeToString(xlsx));
        Process process = runner.inheritIO().start();
        try {
            assertThat(process.waitFor(90, TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).isZero();
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    private void muaCod(long sku) throws Exception {
        String email = UUID.randomUUID() + "@example.invalid";
        long id = jdbc.sql("""
            INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,'fixture','Fixture','CUSTOMER')
            RETURNING ma_nguoi_dung
            """).param(email).query(Long.class).single();
        long diaChi = jdbc.sql("""
            INSERT INTO dia_chi_nguoi_dung(ma_nguoi_dung,ten_nguoi_nhan,so_dien_thoai,dia_chi_chi_tiet,la_mac_dinh)
            VALUES (?,'Fixture','0000000000','Fixture',TRUE) RETURNING ma_dia_chi
            """).param(id).query(Long.class).single();
        var user = users.loadUserByUsername(email);
        var session = new MockHttpSession();
        mvc.perform(post("/cart/items").with(user(user)).session(session).with(csrf()).param("variant", Long.toString(sku)))
            .andExpect(redirectedUrl("/cart"));
        var quote = mvc.perform(post("/checkout/quote").with(user(user)).session(session).with(csrf())
                .param("addressId", Long.toString(diaChi))).andExpect(model().attribute("baoGiaHopLe", true)).andReturn().getModelAndView();
        String url = mvc.perform(post("/checkout").with(user(user)).session(session).with(csrf())
                .param("addressId", Long.toString(diaChi)).param("maBaoGia", quote.getModel().get("maBaoGia").toString()))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(url).startsWith("/orders/");
    }

    private Truoc xemTruoc(byte[] xlsx) throws Exception {
        var upload = mvc.perform(multipart(ROOT + "/preview").file(tep(xlsx)).with(csrf()))
            .andExpect(redirectedUrl(ROOT + "#catalog-import-preview")).andReturn();
        var session = (MockHttpSession) upload.getRequest().getSession(false);
        var result = mvc.perform(get(ROOT).session(session)).andExpect(status().isOk()).andReturn();
        assertThat(result.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains("Bản xem trước");
        return new Truoc(session, (BanNhap) result.getModelAndView().getModel().get("ban"));
    }

    private String xacNhan(Truoc truoc) throws Exception {
        return mvc.perform(post(ROOT + "/confirm").session(truoc.session()).with(csrf())
            .param("id", truoc.ban().id().toString())).andExpect(status().is3xxRedirection())
            .andReturn().getResponse().getRedirectedUrl();
    }

    private Fixture fixture() {
        String hau = UUID.randomUUID().toString().substring(0, 12);
        long dm = jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES ('Dưỡng ẩm',?) RETURNING ma_danh_muc")
            .param("dm-" + hau).query(Long.class).single();
        long th = jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES ('BeautyShop fixture',?) RETURNING ma_thuong_hieu")
            .param("th-" + hau).query(Long.class).single();
        return new Fixture(hau, dm, th);
    }

    private long count(String sql, Object param) {
        return jdbc.sql(sql).param(param).query(Long.class).single();
    }

    private record Fixture(String hau, long dm, long th) {}
    private record Truoc(MockHttpSession session, BanNhap ban) {}
}
