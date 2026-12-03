package com.beautyshop.integration;

import com.beautyshop.model.DanhGia_Document;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * P23: chạy lại toàn bộ kịch bản sau mua của {@link SauMua_MariaDb_Test} với store {@code mongo}: BR16 kiểm ở MariaDB thật,
 * nội dung đánh giá ghi/đọc ở MongoDB thật ({@code qa_master_*} / {@code beautyshop_test_mongo}). Cần cả {@code P01_MARIADB_TEST} và
 * {@code P23_MONGO_TEST}.
 */
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
@EnabledIfEnvironmentVariable(named = "P23_MONGO_TEST", matches = "true")
@EnabledIfEnvironmentVariable(named = "MONGODB_TEST_URI", matches = "mongodb://127[.]0[.]0[.]1:[0-9]+/(?:qa_master_[a-z0-9_]+|beautyshop_test_mongo)(?:[?].*)?")
class SauMua_MongoDanhGia_Test extends SauMua_MariaDb_Test {
    @Autowired MongoTemplate mongo;

    @BeforeEach
    void xoaDanhGiaMongo() {
        assertThat(mongo.getDb().getName()).matches("qa_master_[a-z0-9_]+|beautyshop_test_mongo");
        // Database MariaDB kiểm thử mới tạo nên mã dòng đơn bắt đầu lại từ 1: xóa document cũ, giữ index.
        mongo.remove(new Query(), DanhGia_Document.class);
    }

    @Test
    void adminChiMoDonKhopVaQuayLaiDungBoLoc() throws Exception {
        var khach = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        var sku = taoSku();
        long don = taoDon(khach.id(), "DELIVERED", 2);
        long muc = themMuc(don, sku.id());
        mvc.perform(post("/orders/items/" + muc + "/review").session(khach.session()).with(csrf())
                .param("soSao", "5").param("noiDung", "Chung tu hop le"))
            .andExpect(redirectedUrl("/orders/" + don));
        var hopLe = mongo.findOne(Query.query(Criteria.where("maChiTietDonHang").is(muc)), DanhGia_Document.class);
        assertThat(hopLe).isNotNull();
        assertThat(hopLe.getDauVetDon()).contains("@");
        var cuHopLe = danhGiaCu(don, themMuc(don, sku.id()), khach.id(), sku, Instant.now(), null);
        var moCoi = danhGiaCu(Long.MAX_VALUE, Long.MAX_VALUE, khach.id(), sku, Instant.now(), null);
        var trungIdCu = danhGiaCu(don, themMuc(don, sku.id()), khach.id(), sku, Instant.EPOCH, null);
        var trungIdMoi = danhGiaCu(don, themMuc(don, sku.id()), khach.id(), sku, Instant.now(), "don-tu-schema-cu");
        var saiChu = danhGiaCu(don, themMuc(don, sku.id()), Long.MAX_VALUE, sku, Instant.now(), null);

        var list = mvc.perform(get("/admin/reviews").session(admin.session())
                .param("status", "CHO_DUYET").param("stars", "5").param("product", Long.toString(sku.sanPham())).param("page", "0"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        String chiTiet = "/admin/orders/" + don + "?review=" + hopLe.getId()
            + "&reviewStatus=CHO_DUYET&reviewStars=5&reviewProduct=" + sku.sanPham() + "&reviewPage=0";
        assertThat(list).contains(chiTiet.replace("&", "&amp;"), "?review=" + cuHopLe.getId(),
            "Không tìm thấy đơn mua trong database hiện tại", "Đơn #" + Long.MAX_VALUE);
        for (var loi : List.of(moCoi, trungIdCu, trungIdMoi, saiChu)) {
            assertThat(list).contains("review-" + loi.getId()).doesNotContain("?review=" + loi.getId());
        }
        assertThat(mongo.count(new Query(), DanhGia_Document.class)).isEqualTo(6);

        var route = URI.create(chiTiet);
        String quayLai = "/admin/reviews?focus=" + hopLe.getId() + "&status=CHO_DUYET&stars=5&product="
            + sku.sanPham() + "&page=0#review-" + hopLe.getId();
        mvc.perform(get(route).session(admin.session()))
            .andExpect(status().isOk()).andExpect(model().attribute("backToReviews", quayLai))
            .andExpect(content().string(containsString("Quay lại đánh giá")));
        mvc.perform(get(URI.create(quayLai.split("#")[0])).session(admin.session()))
            .andExpect(status().isOk()).andExpect(model().attribute("focusReviewOrder", hopLe.getId()));
        mvc.perform(get("/admin/orders/" + Long.MAX_VALUE).session(admin.session())).andExpect(status().isNotFound());
        mvc.perform(get(route).session(khach.session())).andExpect(status().isForbidden());
        mvc.perform(get("/admin/reviews").session(khach.session())).andExpect(status().isForbidden());
    }

    private DanhGia_Document danhGiaCu(long don, long muc, long khach, Sku sku, Instant ngay, String dauVetDon) {
        var d = new DanhGia_Document();
        d.setMaDonHang(don);
        d.setMaChiTietDonHang(muc);
        d.setMaNguoiDung(khach);
        d.setMaSanPham(sku.sanPham());
        d.setMaBienThe(sku.id());
        d.setDauVetDon(dauVetDon);
        d.setTenHienThi("Fixture");
        d.setSoSao(5);
        d.setHienThi(false);
        d.setNgayTao(ngay);
        return mongo.insert(d);
    }
}
