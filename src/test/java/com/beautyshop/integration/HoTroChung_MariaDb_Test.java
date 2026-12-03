package com.beautyshop.integration;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.HoTroChung_Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
class HoTroChung_MariaDb_Test {
    private static final String API = "/live-support/api";
    @Autowired JdbcClient jdbc;
    @Autowired MockMvc mvc;
    @Autowired UserDetailsService users;
    @Autowired PasswordEncoder encoder;
    @Autowired HoTroChung_Service hoTro;
    @Autowired ObjectMapper json;

    @Test
    void khachCoMotPhongVaKhongTheTruyCapPhongKhacHayApiAdmin() throws Exception {
        var khachA = taiKhoan("CUSTOMER");
        var khachB = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        mvc.perform(get("/account/live-support")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get(API + "/admin/inbox")).andExpect(status().isUnauthorized());
        mvc.perform(get("/account/live-support").with(user(khachA)))
            .andExpect(content().string(containsString("Bắt đầu chat với Admin")));
        mvc.perform(post("/account/live-support").with(user(khachA))).andExpect(status().isForbidden());
        UUID phong = moPhong(khachA);
        assertThat(moPhong(khachA)).isEqualTo(phong);
        mvc.perform(get("/account/live-support").with(user(khachA)))
            .andExpect(content().string(containsString("data-room=\"" + phong + "\"")))
            .andExpect(content().string(not(containsString("Nhật ký nội bộ"))));
        mvc.perform(get("/admin/live-support/" + phong).with(user(admin))).andExpect(status().isOk());
        mvc.perform(get(lichSu("customer", phong))).andExpect(status().isUnauthorized());
        mvc.perform(get(lichSu("customer", phong)).with(user(khachB))).andExpect(status().isNotFound());
        mvc.perform(get(lichSu("customer", UUID.randomUUID())).with(user(khachA))).andExpect(status().isNotFound());
        mvc.perform(get(lichSu("admin", phong)).with(user(khachA))).andExpect(status().isForbidden());
        mvc.perform(get(API + "/admin/" + phong + "/audit").with(user(khachA))).andExpect(status().isForbidden());
        mvc.perform(post(API + "/admin/" + phong + "/resolve").with(user(khachA)).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(API + "/rooms/" + phong + "/reopen").with(user(khachB)).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post(API + "/rooms/" + phong + "/messages").with(user(khachA))
                .param("requestId", UUID.randomUUID().toString()).param("text", "CSRF"))
            .andExpect(status().isForbidden());
        mvc.perform(post(API + "/rooms/" + phong + "/messages").with(user(khachA)).with(csrf().useInvalidToken())
                .param("requestId", UUID.randomUUID().toString()).param("text", "CSRF"))
            .andExpect(status().isForbidden());
    }

    @Test
    void locTatCaGomCaCuocDaXuLyTrongHtmlVaApi() throws Exception {
        var admin = taiKhoan("ADMIN");
        String moi = moPhong(taiKhoan("CUSTOMER")).toString();
        UUID daTraLoi = moPhong(taiKhoan("CUSTOMER"));
        hoTro.gui(admin, daTraLoi, UUID.randomUUID(), "Đã phản hồi");
        UUID daXuLy = moPhong(taiKhoan("CUSTOMER"));
        hoTro.doiTrangThai(admin, daXuLy, true);

        String inbox = API + "/admin/inbox";
        mvc.perform(get(inbox).with(user(admin)).param("loc", "TAT_CA"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.phong[*].maCuoc").value(hasItems(moi, daTraLoi.toString(), daXuLy.toString())));
        mvc.perform(get(inbox).with(user(admin)))
            .andExpect(jsonPath("$.phong[*].maCuoc").value(hasItems(moi, daTraLoi.toString(), daXuLy.toString())));
        mvc.perform(get(inbox).with(user(admin)).param("loc", "MOI"))
            .andExpect(jsonPath("$.phong[*].maCuoc").value(hasItem(moi)))
            .andExpect(jsonPath("$.phong[*].maCuoc").value(not(hasItem(daTraLoi.toString()))))
            .andExpect(jsonPath("$.phong[*].maCuoc").value(not(hasItem(daXuLy.toString()))));
        mvc.perform(get("/admin/live-support").with(user(admin)))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("value=\"TAT_CA\" selected=\"selected\">Tất cả")))
            .andExpect(content().string(not(containsString("Đang mở"))))
            .andExpect(content().string(containsString("loc=TAT_CA")))
            .andExpect(content().string(containsString("/admin/live-support/" + daXuLy)));
    }

    @Test
    void haiAdminGuiDongThoiVaLuuDanhTinhChiChoAdmin() throws Exception {
        var khach = taiKhoan("CUSTOMER");
        var adminA = taiKhoan("ADMIN");
        var adminB = taiKhoan("ADMIN");
        UUID phong = moPhong(khach);
        long tinKhach = Long.parseLong(hoTro.gui(khach, phong, UUID.randomUUID(), "Cần hỗ trợ"));
        var dongThoi = new CountDownLatch(1);
        String idA;
        String idB;
        try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
            var traLoiA = threads.submit(() -> {
                dongThoi.await();
                return hoTro.gui(adminA, phong, UUID.randomUUID(), "<img src=x onerror=qa>");
            });
            var traLoiB = threads.submit(() -> {
                dongThoi.await();
                return hoTro.gui(adminB, phong, UUID.randomUUID(), "Phản hồi B");
            });
            dongThoi.countDown();
            idA = traLoiA.get(10, TimeUnit.SECONDS);
            idB = traLoiB.get(10, TimeUnit.SECONDS);
        }
        assertThat(idA).isNotEqualTo(idB);
        var khachJson = mvc.perform(get(lichSu("customer", phong)).with(user(khach)).param("after", Long.toString(tinKhach)))
            .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.trangThai").value("DA_TRA_LOI")).andReturn();
        var tin = docJson(khachJson).get("tin");
        assertThat(tin.size()).isEqualTo(2);
        assertThat(tin.get(0).get("id").asLong()).isLessThan(tin.get(1).get("id").asLong());
        for (var dong : tin) {
            assertThat(dong.propertyStream().map(java.util.Map.Entry::getKey)).containsExactlyInAnyOrder("id", "tuAdmin", "text", "ngay");
            assertThat(dong.get("tuAdmin").asBoolean()).isTrue();
        }
        var adminJson = mvc.perform(get(lichSu("admin", phong)).with(user(adminB)).param("after", Long.toString(tinKhach)))
            .andExpect(status().isOk()).andReturn();
        assertThat(docJson(adminJson).get("tin").valueStream().map(dong -> dong.get("maNguoiGui").asText()))
            .containsExactlyInAnyOrder(Long.toString(adminA.getMaNguoiDung()), Long.toString(adminB.getMaNguoiDung()));

        assertThat(chuaDoc(adminA, phong)).isEqualTo(1);
        assertThat(chuaDoc(adminB, phong)).isEqualTo(1);
        mvc.perform(post(API + "/rooms/" + phong + "/read").with(user(adminA)).with(csrf())
                .param("last", Long.toString(tinKhach))).andExpect(status().isNoContent());
        assertThat(chuaDoc(adminA, phong)).isZero();
        assertThat(chuaDoc(adminB, phong)).isEqualTo(1);
        mvc.perform(get(API + "/admin/inbox").with(user(adminB)).param("loc", "DA_TRA_LOI"))
            .andExpect(content().string(containsString(phong.toString())))
            .andExpect(content().string(not(containsString(khach.getUsername()))))
            .andExpect(content().string(not(containsString("maNguoiGui"))));
    }

    @Test
    void guiLapGioiHanTanSuatVaKhoaGuiSauKhiDong() throws Exception {
        var khach = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        UUID phong = moPhong(khach);
        UUID request = UUID.randomUUID();
        var sent = gui(khach, phong, request, "Nội dung đầu", 200);
        assertThat(docJson(gui(khach, phong, request, "Nội dung đầu", 200))).isEqualTo(docJson(sent));
        gui(khach, phong, request, "Nội dung khác", 409);
        gui(khach, phong, UUID.randomUUID(), "   ", 400);
        gui(khach, phong, UUID.randomUUID(), "a".repeat(1001), 400);
        for (int i = 1; i < 15; i++) gui(khach, phong, UUID.randomUUID(), "Tin số " + i, 200);
        gui(khach, phong, UUID.randomUUID(), "Vượt giới hạn", 429);
        mvc.perform(post(API + "/admin/" + phong + "/resolve").with(user(admin)).with(csrf()))
            .andExpect(status().isNoContent());
        gui(khach, phong, UUID.randomUUID(), "Sau khi đóng", 409);
        assertThat(docJson(gui(khach, phong, request, "Nội dung đầu", 200))).isEqualTo(docJson(sent));
        mvc.perform(get(API + "/admin/inbox").with(user(admin)).param("loc", "DA_XU_LY"))
            .andExpect(content().string(containsString(phong.toString())));
        mvc.perform(post(API + "/rooms/" + phong + "/reopen").with(user(khach)).with(csrf()))
            .andExpect(status().isNoContent());
        mvc.perform(get(API + "/admin/" + phong + "/audit").with(user(admin)))
            .andExpect(jsonPath("$[0].moi").value("MOI"))
            .andExpect(jsonPath("$[0].maNguoiThucHien").value(Long.toString(khach.getMaNguoiDung())))
            .andExpect(jsonPath("$[1].moi").value("DA_XU_LY"))
            .andExpect(jsonPath("$[1].maNguoiThucHien").value(Long.toString(admin.getMaNguoiDung())));
        gui(admin, phong, UUID.randomUUID(), "Cảm ơn", 200);
    }

    @Test
    void lichSuPhanTrangVaCursorKhongDuocDungChoPhongKhac() throws Exception {
        var khach = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        var khachKhac = taiKhoan("CUSTOMER");
        UUID phong = moPhong(khach);
        UUID phongKhac = moPhong(khachKhac);
        String idKhac = hoTro.gui(khachKhac, phongKhac, UUID.randomUUID(), "Riêng tư");
        for (int tin = 0; tin < 43; tin++) {
            jdbc.sql("""
                INSERT INTO tin_ho_tro_chung(ma_cuoc, ma_nguoi_gui, tu_admin, ma_gui, noi_dung)
                VALUES(?,?,FALSE,?,?)
                """).params(phong.toString(), khach.getMaNguoiDung(), UUID.randomUUID().toString(), "QA " + tin).update();
        }
        var trangMoi = hoTro.lichSuKhach(khach, phong, 0, Long.MAX_VALUE);
        assertThat(trangMoi.tin()).hasSize(40);
        assertThat(trangMoi.conTin()).isTrue();
        long dau = Long.parseLong(trangMoi.tin().getFirst().id());
        assertThat(hoTro.lichSuKhach(khach, phong, 0, dau).tin()).hasSize(3);
        assertThat(hoTro.lichSuKhach(khach, phong, dau, Long.MAX_VALUE).tin()).hasSize(39);
        mvc.perform(post(API + "/rooms/" + phong + "/read").with(user(admin)).with(csrf()).param("last", idKhac))
            .andExpect(status().isNotFound());
    }

    private PhienNguoiDung taiKhoan(String vaiTro) {
        String email = UUID.randomUUID() + "@example.invalid";
        jdbc.sql("INSERT INTO nguoi_dung(email, mat_khau_bam, ho_ten, vai_tro) VALUES(?,?,?,?)")
            .params(email, encoder.encode(UUID.randomUUID().toString()), "Tài khoản fixture", vaiTro).update();
        return (PhienNguoiDung) users.loadUserByUsername(email);
    }

    private UUID moPhong(PhienNguoiDung phien) throws Exception {
        mvc.perform(post("/account/live-support").with(user(phien)).with(csrf()))
            .andExpect(redirectedUrl("/account/live-support"));
        return UUID.fromString(hoTro.cuocCuaKhach(phien).orElseThrow().maCuoc());
    }

    private long chuaDoc(PhienNguoiDung admin, UUID phong) {
        return hoTro.inbox(admin, HoTroChung_Service.Loc.TAT_CA, 0).phong().stream()
            .filter(row -> row.maCuoc().equals(phong.toString())).findFirst().orElseThrow().chuaDoc();
    }

    private MvcResult gui(PhienNguoiDung phien, UUID phong, UUID requestId, String text, int status) throws Exception {
        return mvc.perform(post(API + "/rooms/" + phong + "/messages").with(user(phien)).with(csrf())
                .param("requestId", requestId.toString()).param("text", text))
            .andExpect(status().is(status)).andReturn();
    }

    private com.fasterxml.jackson.databind.JsonNode docJson(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsByteArray());
    }

    private static String lichSu(String role, UUID phong) {
        return API + "/" + role + "/" + phong + "/messages";
    }
}
