package com.beautyshop.integration;

import com.beautyshop.dto.AnhSanPham_Dto;
import com.beautyshop.service.ThuVienAnhSanPham_Service;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "app.uploads.product-dir=target/image07-uploads", "app.uploads.sku-dir=target/image07-sku-uploads",
    "server.address=127.0.0.1"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
@QuanTriFixture
class ThuVienAnhSanPham_MariaDb_Test {
    private static final String ADMIN = "/admin/catalog/products";
    private static final String VANICREAM = "/product-images/DEMO-026/main.png";
    private static final String VANICREAM_B = "/product-images/DEMO-026-B/main.png";
    private static final Path UPLOADS = Path.of("target/image07-uploads");
    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired PasswordEncoder encoder;
    @LocalServerPort int port;

    @Test
    void themMotHaiBaAnhDoiThuTuAnhChinhThayVaXoa() throws Exception {
        var duLieu = duLieu();
        mvc.perform(get(ADMIN + "/new")).andExpect(status().isOk())
            .andExpect(content().string(containsString("name=\"gallerySlots[2].file\"")));
        mvc.perform(form(duLieu, null).file(tep(0, "png"))).andExpect(redirectedUrl(ADMIN));
        long ma = ma(duLieu);
        var mot = gallery(ma);
        assertThat(mot).hasSize(1);
        assertThat(mot.getFirst().anhChinh()).isTrue();
        String dau = mot.getFirst().url();
        mvc.perform(get(dau).with(anonymous())).andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("image/png"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        mvc.perform(form(duLieu, ma).file(tep(1, "jpg"))).andExpect(redirectedUrl(ADMIN));
        var hai = gallery(ma);
        assertThat(hai).hasSize(2);
        String haiUrl = hai.get(1).url();
        mvc.perform(head(haiUrl).with(anonymous())).andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("image/jpeg"));
        mvc.perform(form(duLieu, ma).file(tep(2, "png"))).andExpect(redirectedUrl(ADMIN));
        var ba = gallery(ma);
        assertThat(ba).hasSize(3);
        String baUrl = ba.getLast().url();

        var guiLai = form(duLieu, ma);
        var sapXep = form(duLieu, ma);
        sapXep.params(new org.springframework.util.LinkedMultiValueMap<>(java.util.Map.of(
            "gallerySlots[0].position", List.of("3"), "gallerySlots[1].position", List.of("1"),
            "gallerySlots[2].position", List.of("2"), "galleryPrimary", List.of("2"))));
        mvc.perform(sapXep).andExpect(redirectedUrl(ADMIN));
        assertThat(gallery(ma)).containsExactly(new AnhSanPham_Dto(haiUrl, false),
            new AnhSanPham_Dto(baUrl, true), new AnhSanPham_Dto(dau, false));
        mvc.perform(guiLai).andExpect(model().attributeHasErrors("form"));
        mvc.perform(get(ADMIN).param("q", duLieu.slug())).andExpect(content().string(containsString(baUrl)));

        long vani = sku(ma, VANICREAM, 10);
        long vaniB = sku(ma, VANICREAM_B, 20);
        String pdp = "/products/" + duLieu.slug();
        mvc.perform(get(pdp).param("variant", Long.toString(vani)).with(anonymous()))
            .andExpect(content().string(containsString("src=\"" + baUrl + "\"")))
            .andExpect(content().string(containsString("src=\"" + VANICREAM + "\"")))
            .andExpect(content().string(not(containsString(VANICREAM_B))));
        mvc.perform(get(pdp).param("variant", Long.toString(vaniB)).with(anonymous()))
            .andExpect(content().string(containsString("src=\"" + VANICREAM_B + "\"")))
            .andExpect(content().string(not(containsString(VANICREAM))));
        mvc.perform(get(pdp).param("variant", "-1").with(anonymous())).andExpect(status().isNotFound());

        mvc.perform(form(duLieu, ma).file(tep(0, "png"))).andExpect(redirectedUrl(ADMIN));
        assertThat(gallery(ma).getFirst().url()).isNotEqualTo(haiUrl);
        mvc.perform(get(haiUrl).with(anonymous())).andExpect(status().isNotFound());
        assertThat(tepTrenDia(haiUrl)).doesNotExist();
        // Even a legacy SKU reference to a gallery file prevents physical deletion.
        sku(ma, dau, 30);
        mvc.perform(form(duLieu, ma).param("gallerySlots[2].remove", "true")).andExpect(redirectedUrl(ADMIN));
        assertThat(gallery(ma)).hasSize(2);
        assertThat(tepTrenDia(dau)).isRegularFile();
        mvc.perform(get(dau).with(anonymous())).andExpect(status().isOk());
    }

    @Test
    void chanAnhThuTuSaiMimeQuaLonVaDonTepKhiRollback() throws Exception {
        var duLieu = duLieu();
        var sauDo = duLieu();
        mvc.perform(form(duLieu, null).file(tep(0, "png"))).andExpect(redirectedUrl(ADMIN));
        mvc.perform(form(sauDo, null)).andExpect(redirectedUrl(ADMIN));
        long ma = ma(duLieu);
        var truoc = gallery(ma);
        long demTep = demTep();

        mvc.perform(form(duLieu, ma).file(tep(0, "png")).file(tep(1, "png")).file(tep(2, "png")).file(tep(3, "png")))
            .andExpect(model().attributeHasErrors("form"))
            .andExpect(content().string(containsString("Chỉ chọn tối đa 3 ảnh sản phẩm.")));
        mvc.perform(form(duLieu, ma).file(tep(0, "png")).file(new MockMultipartFile(
            "gallerySlots[1].file", "anh.png", "image/jpeg", tep(0, "png").getBytes())))
            .andExpect(model().attributeHasErrors("form"));
        mvc.perform(form(duLieu, ma).file(new MockMultipartFile("gallerySlots[1].file", "anh.png", "image/png",
            new byte[2 * 1024 * 1024 + 1]))).andExpect(model().attributeHasErrors("form"));
        mvc.perform(form(sauDo, ma).file(tep(0, "jpg"))).andExpect(model().attributeHasErrors("form"));
        assertThat(gallery(ma)).isEqualTo(truoc);
        assertThat(tepTrenDia(truoc.getFirst().url())).isRegularFile();
        assertThat(demTep()).isEqualTo(demTep);
    }

    @Test
    void roleCsrfVaAnhSkuChiTacDongLenBienThe() throws Exception {
        var cuaMinh = duLieu();
        var khac = duLieu();
        mvc.perform(form(cuaMinh, null).file(tep(0, "png"))).andExpect(redirectedUrl(ADMIN));
        mvc.perform(form(khac, null).file(tep(0, "png"))).andExpect(redirectedUrl(ADMIN));
        long mot = ma(cuaMinh);
        long hai = ma(khac);
        long bienThe = sku(mot, VANICREAM, 10);
        var anhMot = gallery(mot);
        var anhHai = gallery(hai);
        mvc.perform(multipart(ADMIN + "/" + hai + "/edit").file(tep(0, "png"))).andExpect(status().isForbidden());
        mvc.perform(form(khac, hai).file(tep(0, "png")).with(user("fixture").roles("CUSTOMER")))
            .andExpect(status().isForbidden());
        mvc.perform(get(ADMIN + "/-1/edit")).andExpect(status().isNotFound());
        mvc.perform(get("/uploads/product/unknown.png").with(anonymous())).andExpect(status().isNotFound());

        String baseSku = ADMIN + "/" + mot + "/variants";
        mvc.perform(multipart(baseSku + "/" + bienThe + "/edit").file(new MockMultipartFile(
                "hinhAnh", "sku.png", "image/png", tep(0, "png").getBytes())).with(csrf())
            .param("tenBienThe", "Fixture SKU").param("giaBan", "10").param("soLuongTrongKho", "1")
            .param("dangHoatDong", "true")).andExpect(redirectedUrl(baseSku));
        assertThat(jdbc.sql("SELECT url_hinh_anh FROM bien_the_san_pham WHERE ma_bien_the=?")
            .param(bienThe).query(String.class).single()).startsWith("/uploads/sku/");
        assertThat(gallery(mot)).isEqualTo(anhMot);
        assertThat(gallery(hai)).isEqualTo(anhHai);
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "IMAGE07_PLAYWRIGHT", matches = ".+")
    void trinhDuyet1440Va390() throws Exception {
        var duLieu = duLieu();
        mvc.perform(form(duLieu, null)).andExpect(redirectedUrl(ADMIN));
        long ma = ma(duLieu);
        long skuA = sku(ma, VANICREAM, 10);
        long skuB = sku(ma, VANICREAM_B, 20);
        String email = UUID.randomUUID() + "@example.invalid";
        String password = UUID.randomUUID().toString();
        jdbc.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,'Fixture','ADMIN')")
            .params(email, encoder.encode(password)).update();
        var browser = new ProcessBuilder("node", "docs/qa/IMAGE-07/browser.cjs", "http://127.0.0.1:" + port,
            duLieu.slug(), Long.toString(ma), Long.toString(skuA), Long.toString(skuB));
        browser.environment().put("IMAGE07_QA_USER", email);
        browser.environment().put("IMAGE07_QA_PASS", password);
        for (int i = 0; i < 3; i++) {
            browser.environment().put("IMAGE07_QA_IMAGE_" + i,
                java.util.Base64.getEncoder().encodeToString(tep(i, "png").getBytes()));
        }
        var process = browser.inheritIO().start();
        try {
            assertThat(process.waitFor(90, TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).isZero();
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    private DuLieu duLieu() {
        String id = UUID.randomUUID().toString();
        long danhMuc = jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES ('Dưỡng da',?) RETURNING ma_danh_muc")
            .param("dm-" + id).query(Long.class).single();
        long thuongHieu = jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES ('BeautyShop',?) RETURNING ma_thuong_hieu")
            .param("th-" + id).query(Long.class).single();
        return new DuLieu("image07-" + id, danhMuc, thuongHieu);
    }

    private long ma(DuLieu duLieu) {
        return jdbc.sql("SELECT ma_san_pham FROM san_pham WHERE duong_dan=?").param(duLieu.slug()).query(Long.class).single();
    }

    private List<AnhSanPham_Dto> gallery(Long ma) {
        if (ma == null) return List.of();
        return jdbc.sql("SELECT url_hinh_anh, anh_chinh FROM anh_san_pham WHERE ma_san_pham=? ORDER BY thu_tu")
            .param(ma).query((rs, row) -> new AnhSanPham_Dto(rs.getString(1), rs.getBoolean(2))).list();
    }

    private long sku(long ma, String url, int gia) {
        return jdbc.sql("""
            INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho,url_hinh_anh)
            VALUES (?,?,'Fixture SKU',?,1,?) RETURNING ma_bien_the
            """).params(ma, "QA-" + UUID.randomUUID(), gia, url).query(Long.class).single();
    }

    private MockMultipartHttpServletRequestBuilder form(DuLieu duLieu, Long ma) {
        var request = multipart(ADMIN + (ma == null ? "/new" : "/" + ma + "/edit"));
        request.with(csrf()).param("name", "Kem dưỡng ẩm kiểm thử").param("slug", duLieu.slug())
            .param("active", "true").param("categoryId", Long.toString(duLieu.danhMuc()))
            .param("brandId", Long.toString(duLieu.thuongHieu()))
            .param("galleryRevision", ThuVienAnhSanPham_Service.phienBan(null, gallery(ma)));
        return request;
    }

    private MockMultipartFile tep(int o, String dinhDang) throws Exception {
        var anh = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        var graphics = anh.createGraphics();
        try {
            graphics.setColor(List.of(new Color(232, 216, 195), new Color(170, 186, 173), new Color(225, 193, 187)).get(o % 3));
            graphics.fillRect(0, 0, 256, 256);
            graphics.setColor(new Color(64, 49, 42));
            graphics.drawString("BeautyShop | " + (o + 1), 82, 128);
        } finally {
            graphics.dispose();
        }
        var output = new ByteArrayOutputStream();
        ImageIO.write(anh, dinhDang, output);
        String mime = "png".equals(dinhDang) ? "image/png" : "image/jpeg";
        return new MockMultipartFile("gallerySlots[" + o + "].file", "anh." + dinhDang, mime, output.toByteArray());
    }

    private Path tepTrenDia(String url) { return UPLOADS.resolve(url.substring(url.lastIndexOf('/') + 1)); }

    private long demTep() throws Exception {
        try (var paths = Files.walk(UPLOADS)) { return paths.filter(Files::isRegularFile).count(); }
    }

    private record DuLieu(String slug, long danhMuc, long thuongHieu) {}
}
