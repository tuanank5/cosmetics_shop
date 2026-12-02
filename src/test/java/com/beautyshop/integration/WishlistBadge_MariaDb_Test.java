package com.beautyshop.integration;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
class WishlistBadge_MariaDb_Test extends DoiTraFixture {
    private static final String COUNT = "/account/wishlist/count";

    @Test
    void badgeDemSanPhamDuyNhatTheoChuSauMoiThaoTacVaKhiTaiLai() throws Exception {
        var a = taiKhoan("CUSTOMER");
        var b = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        var sku = taoSku();
        jdbc.sql("""
            INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho)
            VALUES (?, ?, 'Biến thể QA thứ hai', 120000, 5)
            """).params(sku.sanPham(), UUID.randomUUID().toString()).update();
        String dau = "/account/wishlist/" + sku.sanPham();
        String hai = "/account/wishlist/" + taoSku().sanPham();

        mvc.perform(get(COUNT)).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get(COUNT).session(admin.session())).andExpect(status().isForbidden());
        mvc.perform(get(COUNT).session(a.session())).andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store")).andExpect(jsonPath("$.count").value(0));
        mvc.perform(post(dau).session(a.session()).header("X-Wishlist-Partial", "1"))
            .andExpect(status().isForbidden());

        doiYeuThich(a, dau, true, 1);
        doiYeuThich(a, dau, true, 1);
        doiYeuThich(a, hai, true, 2);
        mvc.perform(get(COUNT).session(b.session()).param("maNguoiDung", Long.toString(a.id())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
        mvc.perform(get("/account/wishlist").session(a.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("aria-label=\"2 sản phẩm yêu thích\"")));
        mvc.perform(get("/cart").session(a.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("aria-label=\"2 sản phẩm yêu thích\"")));
        mvc.perform(post("/account/wishlist/" + Long.MAX_VALUE).session(a.session()).with(csrf())
                .header("X-Wishlist-Partial", "1"))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.count").value(2));

        doiYeuThich(a, dau + "/delete", false, 1);
        doiYeuThich(a, dau + "/delete", false, 1);
        doiYeuThich(a, hai + "/delete", false, 0);
        mvc.perform(post("/logout").session(a.session()).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/")).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("data-wishlist-badge"))));
    }

    private void doiYeuThich(TaiKhoan taiKhoan, String url, boolean daLuu, int soLuong) throws Exception {
        mvc.perform(post(url).session(taiKhoan.session()).with(csrf()).header("X-Wishlist-Partial", "1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.saved").value(daLuu))
            .andExpect(jsonPath("$.count").value(soLuong));
    }
}
