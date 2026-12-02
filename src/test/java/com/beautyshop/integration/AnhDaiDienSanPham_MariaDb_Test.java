package com.beautyshop.integration;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"app.uploads.sku-dir=target/product-main-image-uploads", "server.address=127.0.0.1"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
@QuanTriFixture
class AnhDaiDienSanPham_MariaDb_Test {
    private static final String ADMIN = "/admin/catalog/products";
    private static final Path UPLOADS = Path.of("target/product-main-image-uploads");
    private static final String ANH_SKU = "/product-images/DEMO-001/main.png";
    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired PasswordEncoder encoder;
    @LocalServerPort int port;

    @Test
    @EnabledIfEnvironmentVariable(named = "PRODUCT_IMAGE_PLAYWRIGHT", matches = ".+")
    void trinhDuyetThucUploadXemTruocVaResponsive() throws Exception {
        var duLieu = duLieu();
        String tenDangNhap = UUID.randomUUID() + "@example.invalid";
        String matKhau = UUID.randomUUID().toString();
        jdbc.sql("""
            INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,'Fixture browser','ADMIN')
            """).params(tenDangNhap, encoder.encode(matKhau)).update();
        var browser = new ProcessBuilder("node", "docs/qa/PRODUCT-IMAGE-01/browser.cjs",
            "http://127.0.0.1:" + port, duLieu.slug(), Long.toString(duLieu.danhMuc()), Long.toString(duLieu.thuongHieu()));
        browser.environment().put("PRODUCT_IMAGE_QA_USER", tenDangNhap);
        browser.environment().put("PRODUCT_IMAGE_QA_PASS", matKhau);
        browser.environment().put("PRODUCT_IMAGE_QA_PNG", java.util.Base64.getEncoder().encodeToString(anh("png", 30, 20).getBytes()));
        var process = browser.inheritIO().start();
        try {
            assertThat(process.waitFor(90, TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).isZero();
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    @Test
    void taoThayXoaAnhVaHienThiTheoBienThe() throws Exception {
        var duLieu = duLieu();
        mvc.perform(get(ADMIN + "/new")).andExpect(status().isOk())
            .andExpect(content().string(containsString("multipart/form-data")))
            .andExpect(content().string(containsString("Ảnh sản phẩm chung")))
            .andExpect(content().string(containsString("data-gallery-preview")));
        mvc.perform(luu(ADMIN + "/new", duLieu, anh("png", 30, 20))).andExpect(redirectedUrl(ADMIN));
        long ma = maSanPham(duLieu);
        String sua = ADMIN + "/" + ma + "/edit";
        String anhCu = anhCha(ma);
        assertThat(anhCu).matches("/uploads/sku/[a-f0-9-]{36}\\.png");
        assertThat(Files.isRegularFile(tep(anhCu))).isTrue();
        mvc.perform(get(anhCu).with(anonymous())).andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("image/png"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        mvc.perform(get(sua)).andExpect(content().string(containsString(anhCu)))
            .andExpect(content().string(containsString("Xóa ảnh hiện có khi lưu")));
        mvc.perform(luu(sua, duLieu, null)).andExpect(redirectedUrl(ADMIN));
        assertThat(anhCha(ma)).isEqualTo(anhCu);

        long coAnh = bienThe(ma, 10, ANH_SKU);
        long thieuAnh = bienThe(ma, 20, null);
        mvc.perform(get(ADMIN).param("q", duLieu.slug())).andExpect(content().string(containsString(anhCu)));
        mvc.perform(get("/products").param("q", duLieu.slug())).andExpect(status().isOk())
            .andExpect(content().string(containsString("src=\"" + anhCu + "\"")));
        mvc.perform(get("/products/" + duLieu.slug())).andExpect(content().string(containsString("src=\"" + anhCu + "\"")));
        mvc.perform(get("/products/" + duLieu.slug()).param("variant", Long.toString(coAnh)))
            .andExpect(content().string(containsString("src=\"" + ANH_SKU + "\"")));
        mvc.perform(get("/products/" + duLieu.slug()).param("variant", Long.toString(thieuAnh)))
            .andExpect(content().string(containsString("src=\"" + anhCu + "\"")));

        // Một tài liệu SKU cũ có thể tham chiếu cùng ảnh đã lưu trong kho chung.
        long thamChieu = bienThe(ma, 30, anhCu);
        mvc.perform(luu(sua, duLieu, anh("jpg", 30, 20))).andExpect(redirectedUrl(ADMIN));
        String anhMoi = anhCha(ma);
        assertThat(anhMoi).endsWith(".jpg").isNotEqualTo(anhCu);
        mvc.perform(get(sua)).andExpect(content().string(containsString(anhMoi)));
        mvc.perform(get(anhMoi).with(anonymous())).andExpect(content().contentTypeCompatibleWith("image/jpeg"));
        mvc.perform(get(anhCu).with(anonymous())).andExpect(status().isOk());
        assertThat(Files.isRegularFile(tep(anhCu))).isTrue();
        String sku = jdbc.sql("SELECT sku FROM bien_the_san_pham WHERE ma_bien_the=?")
            .param(thamChieu).query(String.class).single();
        mvc.perform(multipart(ADMIN + "/" + ma + "/variants/" + thamChieu + "/edit").with(csrf())
            .param("sku", sku).param("tenBienThe", "Fixture").param("giaBan", "30")
            .param("soLuongTrongKho", "1").param("dangHoatDong", "true").param("xoaHinhAnh", "true"))
            .andExpect(status().is3xxRedirection());
        assertThat(Files.exists(tep(anhCu))).isFalse();

        mvc.perform(luu(sua, duLieu, null).param("xoaHinhAnh", "true")).andExpect(redirectedUrl(ADMIN));
        assertThat(anhCha(ma)).isNull();
        assertThat(Files.exists(tep(anhMoi))).isFalse();
        mvc.perform(get(anhMoi).with(anonymous())).andExpect(status().isNotFound());
        mvc.perform(get(sua)).andExpect(content().string(not(containsString("Xóa ảnh hiện có khi lưu"))));
        mvc.perform(get("/products").param("q", duLieu.slug()))
            .andExpect(content().string(containsString("src=\"" + ANH_SKU + "\"")));
        mvc.perform(get(ANH_SKU).with(anonymous())).andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("image/png"));
        mvc.perform(get("/products/" + duLieu.slug())).andExpect(content().string(containsString("src=\"" + ANH_SKU + "\"")));
        mvc.perform(get("/products/" + duLieu.slug()).param("variant", Long.toString(thieuAnh)))
            .andExpect(content().string(containsString("Chưa có ảnh sản phẩm")));
    }

    @Test
    void kiemTraNoiDungKichThuocVaQuyenGhi() throws Exception {
        var duLieu = duLieu();
        var anh = anh("png", 2, 2);
        mvc.perform(luu(ADMIN + "/new", duLieu, anh).with(anonymous())).andExpect(status().is3xxRedirection());
        mvc.perform(luu(ADMIN + "/new", duLieu, anh).with(user("fixture").roles("CUSTOMER")))
            .andExpect(status().isForbidden());
        mvc.perform(multipart(ADMIN + "/new").file(anh)).andExpect(status().isForbidden());
        long truoc = demTep();
        for (var tapTin : java.util.List.of(
                new MockMultipartFile("hinhAnh", "fake.png", "image/png", new byte[] {12, 34}),
                new MockMultipartFile("hinhAnh", "empty.png", "image/png", new byte[0]),
                new MockMultipartFile("hinhAnh", "../fixture.png", "image/png", anh.getBytes()),
                new MockMultipartFile("hinhAnh", "fake.jpg", "image/jpeg", anh.getBytes()),
                new MockMultipartFile("hinhAnh", "large.png", "image/png", new byte[2 * 1024 * 1024 + 1]),
                anh("png", 2049, 1))) {
            mvc.perform(luu(ADMIN + "/new", duLieu, tapTin))
                .andExpect(model().attributeHasFieldErrors("form", "hinhAnh"));
        }
        assertThat(demTep()).isEqualTo(truoc);
        assertThat(jdbc.sql("SELECT COUNT(*) FROM san_pham WHERE duong_dan=?")
            .param(duLieu.slug()).query(Integer.class).single()).isZero();
        mvc.perform(luu(ADMIN + "/new", duLieu, null)).andExpect(redirectedUrl(ADMIN));
        assertThat(anhCha(maSanPham(duLieu))).isNull();
    }

    @Test
    void loiLuuDatabaseDonAnhMoiVaGiuAnhCu() throws Exception {
        var duLieu = duLieu();
        var trung = duLieu();
        mvc.perform(luu(ADMIN + "/new", duLieu, anh("png", 2, 2))).andExpect(redirectedUrl(ADMIN));
        mvc.perform(luu(ADMIN + "/new", trung, null)).andExpect(redirectedUrl(ADMIN));
        long ma = maSanPham(duLieu);
        String anhCu = anhCha(ma);
        long truoc = demTep();
        mvc.perform(luu(ADMIN + "/new", trung, anh("jpg", 2, 2))).andExpect(model().attributeHasErrors("form"));
        mvc.perform(luu(ADMIN + "/" + ma + "/edit", trung, anh("jpg", 2, 2)))
            .andExpect(model().attributeHasErrors("form"))
            .andExpect(content().string(containsString(anhCu)));
        assertThat(demTep()).isEqualTo(truoc);
        assertThat(anhCha(ma)).isEqualTo(anhCu);
        assertThat(Files.exists(tep(anhCu))).isTrue();
    }

    private record DuLieu(String slug, long danhMuc, long thuongHieu) {}

    private DuLieu duLieu() {
        String id = UUID.randomUUID().toString();
        long dm = jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES ('Fixture',?) RETURNING ma_danh_muc")
            .param("dm-" + id).query(Long.class).single();
        long th = jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES ('Fixture',?) RETURNING ma_thuong_hieu")
            .param("th-" + id).query(Long.class).single();
        return new DuLieu("anh-" + id, dm, th);
    }

    private long maSanPham(DuLieu duLieu) {
        return jdbc.sql("SELECT ma_san_pham FROM san_pham WHERE duong_dan=?").param(duLieu.slug()).query(Long.class).single();
    }

    private String anhCha(long ma) {
        return jdbc.sql("SELECT url_anh_dai_dien FROM san_pham WHERE ma_san_pham=?").param(ma)
            .query((rs, row) -> rs.getString(1)).list().getFirst();
    }

    private long bienThe(long ma, int gia, String url) {
        return jdbc.sql("""
            INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho,url_hinh_anh)
            VALUES (?,?,'Fixture',?,1,?) RETURNING ma_bien_the
            """).params(ma, "QA-" + UUID.randomUUID(), gia, url).query(Long.class).single();
    }

    private MockHttpServletRequestBuilder luu(String url, DuLieu duLieu, MockMultipartFile tapTin) {
        var request = multipart(url);
        if (tapTin != null) request.file(tapTin);
        return request.with(csrf()).param("name", "Fixture " + duLieu.slug()).param("slug", duLieu.slug()).param("active", "true")
            .param("categoryId", Long.toString(duLieu.danhMuc())).param("brandId", Long.toString(duLieu.thuongHieu()));
    }

    private MockMultipartFile anh(String dinhDang, int rong, int cao) throws Exception {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(rong, cao, BufferedImage.TYPE_INT_RGB), dinhDang, bytes);
        return new MockMultipartFile("hinhAnh", "fixture." + dinhDang, "jpg".equals(dinhDang) ? "image/jpeg" : "image/png", bytes.toByteArray());
    }

    private Path tep(String url) { return UPLOADS.resolve(url.substring(url.lastIndexOf('/') + 1)); }

    private long demTep() throws Exception {
        if (!Files.exists(UPLOADS)) return 0;
        try (var files = Files.list(UPLOADS)) { return files.count(); }
    }
}
