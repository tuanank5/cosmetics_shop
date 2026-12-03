package com.beautyshop.integration;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "app.ai.enabled=false", "app.shop.preview-enabled=true",
    "BEAUTYSHOP_CONTACT_PHONE=", "BEAUTYSHOP_CONTACT_EMAIL="
})
@ActiveProfiles("dev")
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
class ThongTinCuaHang_MariaDb_Test {
    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @LocalServerPort int port;

    @Test
    void shippingLienHeNoIndexVaKhongCoThaoTacGhi() throws Exception {
        mvc.perform(get("/shop"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Robots-Tag", "noindex, nofollow"))
            .andExpect(content().string(containsString("<h1>Giới thiệu</h1>")))
            .andExpect(content().string(not(containsString("Bản xem trước, chờ duyệt nội dung công bố."))));
        mvc.perform(get("/shop/shipping"))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(header().string("X-Robots-Tag", "noindex, nofollow"))
            .andExpect(content().string(containsString("25.000")))
            .andExpect(content().string(containsString("500.000")));
        mvc.perform(get("/shop/contact")).andExpect(status().isOk())
            .andExpect(content().string(containsString("Chưa cấu hình kênh liên hệ cho bản xem trước.")));
        mvc.perform(get("/shop/unavailable")).andExpect(status().isNotFound());
        mvc.perform(post("/shop/faq")).andExpect(status().isForbidden());
        mvc.perform(post("/shop/faq").with(user("fixture").roles("CUSTOMER")).with(csrf()))
            .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void faqGioiHanDauVaoVaEscapeTuKhoa() throws Exception {
        mvc.perform(get("/shop/faq").param("q", "a".repeat(161))).andExpect(status().isBadRequest());
        mvc.perform(get("/shop/faq").param("topic", "unknown")).andExpect(status().isBadRequest());
        mvc.perform(get("/shop/faq").param("q", "<script>demo()</script>")).andExpect(status().isOk())
            .andExpect(content().string(containsString("Chưa tìm thấy câu hỏi phù hợp.")))
            .andExpect(content().string(containsString("&lt;script&gt;demo()&lt;/script&gt;")))
            .andExpect(content().string(not(containsString("<script>demo()</script>"))));
    }

    @Test
    void faqVaChatDocCungBanCapNhatChiTuNguonHopLe() throws Exception {
        try {
            jdbc.sql("""
                INSERT INTO bai_viet_faq (cau_hoi, cau_tra_loi, url_nguon, dang_hoat_dong)
                VALUES ('Fixture phần kiểm định', 'Mẫu đang hoạt động', '/account/returns', TRUE),
                       ('Fixture phần vô hiệu', 'Mẫu chưa công bố', '/account/returns', FALSE),
                       ('Fixture phần nguồn lạ', 'Mẫu nguồn chưa duyệt', 'https://example.invalid/faq', TRUE)
                """).update();
            mvc.perform(get("/shop/faq").param("q", "fixture  phan").param("topic", "DOI_TRA"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Fixture phần kiểm định")))
                .andExpect(content().string(not(containsString("Fixture phần vô hiệu"))))
                .andExpect(content().string(not(containsString("Fixture phần nguồn lạ"))))
                .andExpect(content().string(containsString("href=\"/account/returns\"")));
            mvc.perform(get("/shop/faq").param("q", "fixture").param("topic", "MUA_HANG"))
                .andExpect(content().string(not(containsString("Fixture phần kiểm định"))));

            String cauTraLoiMoi = "Mẫu cập nhật kết quả & có ít hơn 5 sản phẩm";
            jdbc.sql("UPDATE bai_viet_faq SET cau_tra_loi = ?, ngay_cap_nhat = UTC_TIMESTAMP(6) WHERE cau_hoi = ?")
                .params(cauTraLoiMoi, "Fixture phần kiểm định").update();
            mvc.perform(get("/shop/faq").param("q", "cap nhat ket qua"))
                .andExpect(content().string(containsString("Mẫu cập nhật kết quả &amp; có ít hơn 5 sản phẩm")));
            mvc.perform(post("/chat").with(csrf()).param("cauHoi", "Fixture phần kiểm định"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mẫu cập nhật kết quả &amp; có ít hơn 5 sản phẩm")));
        } finally {
            jdbc.sql("DELETE FROM bai_viet_faq WHERE cau_hoi IN (?, ?, ?)")
                .params("Fixture phần kiểm định", "Fixture phần vô hiệu", "Fixture phần nguồn lạ").update();
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "SHOP_BROWSER_SCRIPT", matches = ".+")
    void webKitDiTuFooterDenChinTrangVaTimBangBanPhim() throws Exception {
        var process = new ProcessBuilder("node", System.getenv("SHOP_BROWSER_SCRIPT"), "http://127.0.0.1:" + port)
            .redirectErrorStream(true).start();
        try {
            assertThat(process.waitFor(90, TimeUnit.SECONDS)).isTrue();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(process.exitValue()).as(output).isZero();
            assertThat(output).contains("[SHOP-12 WebKit] PASS");
            System.out.println(output.strip());
        } finally {
            process.destroyForcibly();
        }
    }
}
