package com.beautyshop.integration;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.beautyshop.service.ThongBaoKhuyenMai_Service;
import com.beautyshop.service.ThongBaoKhuyenMai_Service.XemTruoc;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "app.notify.sending-enabled=true")
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
class ThongBaoKhuyenMai_MariaDb_Test extends DoiTraFixture {
    @Autowired ThongBaoKhuyenMai_Service thongBao;
    @Autowired TransactionTemplate tx;
    @LocalServerPort int port;

    @Test
    void luaChonTuCatalogVaCacTrangTaiKhoan() throws Exception {
        var admin = taiKhoan("ADMIN");
        var khach = taiKhoan("CUSTOMER");
        var sku = taoSku();
        for (var path : java.util.List.of("/account", "/orders", "/account/security", "/account/addresses",
                "/account/returns", "/account/wishlist")) {
            mvc.perform(get(path).session(khach.session())).andExpect(status().isOk());
        }
        mvc.perform(post("/account").session(khach.session()).with(csrf()).param("hoTen","Profile QA"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(get("/account").session(khach.session())).andExpect(content().string(containsString("Profile QA")));
        mvc.perform(post("/account").session(khach.session()).param("hoTen","Test")).andExpect(status().isForbidden());
        mvc.perform(get("/orders").session(khach.session()).param("q","EMPTY"))
            .andExpect(content().string(containsString("Chưa có đơn hàng phù hợp")));
        mvc.perform(get("/admin/vouchers/new").session(admin.session())).andExpect(content().string(containsString("data-picker=")));
        mvc.perform(get("/admin/notifications").session(admin.session())).andExpect(content().string(containsString("data-picker=")));
        for (var kind : java.util.List.of("danhMuc","thuongHieu","sanPham","khach","dich")) {
            mvc.perform(post("/admin/options/"+kind).session(admin.session()).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].label").exists());
        }
        mvc.perform(post("/admin/options/dich").session(admin.session()).with(csrf()).param("q",sku.slug()))
            .andExpect(jsonPath("$[0].value").value("/products/"+sku.slug()));
        mvc.perform(post("/admin/options/sanPham").session(admin.session()).with(csrf()).param("selected",Long.toString(sku.sanPham())))
            .andExpect(jsonPath("$[0].value").value(Long.toString(sku.sanPham())));
        mvc.perform(post("/admin/options/khach").session(khach.session()).with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void chanSanPhamNgungBanTruocKhiGui() throws Exception {
        var admin = taiKhoan("ADMIN");
        var customer = taiKhoan("CUSTOMER");
        var sku = taoSku();
        var form = post("/admin/notifications").session(admin.session()).with(csrf())
            .param("tieuDe","QA").param("noiDung","QA").param("duongDan","/products/"+sku.slug())
            .param("kieuNguoiNhan","SELECTED").param("danhSachMa",Long.toString(customer.id()));
        String draft = mvc.perform(form).andExpect(status().is3xxRedirection())
            .andReturn().getResponse().getRedirectedUrl();
        var preview = xem(admin,draft);
        jdbc.sql("UPDATE san_pham SET dang_hoat_dong=FALSE WHERE ma_san_pham=?").param(sku.sanPham()).update();
        mvc.perform(post(draft+"/send").session(admin.session()).with(csrf()).param("phienBan",preview.phienBan()))
            .andExpect(flash().attributeExists("error"));
        mvc.perform(form).andExpect(model().attributeExists("error"));
    }

    @Test
    void thayDoiNguoiNhanVaQuyenDocHaiTab() throws Exception {
        var admin = taiKhoan("ADMIN");
        var a = taiKhoan("CUSTOMER");
        var b = taiKhoan("CUSTOMER");
        var c = taiKhoan("CUSTOMER");
        String maKhach = jdbc.sql("SELECT ma_hien_thi FROM nguoi_dung WHERE ma_nguoi_dung=?")
            .param(a.id()).query(String.class).single();
        assertThat(maKhach).matches("KH[0-9]{8}-[0-9]{5,}");
        String url = tao(admin, "SELECTED", maKhach + "," + b.id() + "," + a.id());
        String ma = url.substring(url.lastIndexOf('/') + 1);
        assertThat(xem(admin, url).soNguoiNhan()).isEqualTo(2);
        assertThat(soDaGui(ma)).isZero();
        var phienCu = xem(admin, url).phienBan();
        jdbc.sql("UPDATE nguoi_dung SET kich_hoat=FALSE WHERE ma_nguoi_dung=?").param(b.id()).update();
        mvc.perform(post(url + "/send").session(admin.session()).with(csrf()).param("phienBan", phienCu))
            .andExpect(flash().attributeExists("error"));
        assertThat(soDaGui(ma)).isZero();
        String phienMoi = xem(admin, url).phienBan();
        mvc.perform(post(url + "/send").session(admin.session()).param("phienBan", phienMoi)).andExpect(status().isForbidden());
        mvc.perform(post(url + "/send").session(a.session()).with(csrf()).param("phienBan", phienMoi)).andExpect(status().isForbidden());
        try (var pool = Executors.newFixedThreadPool(2)) {
            var one = pool.submit(() -> gui(admin, url, phienMoi));
            var two = pool.submit(() -> gui(admin, url, phienMoi));
            assertThat(one.get(15, TimeUnit.SECONDS)).isEqualTo(1);
            assertThat(two.get(15, TimeUnit.SECONDS)).isEqualTo(1);
        }
        assertThat(soDaGui(ma)).isEqualTo(1);
        assertThat(jdbc.sql("""
            SELECT COUNT(*) FROM nhat_ky_quan_tri n JOIN chien_dich_thong_bao c ON n.correlation_id=c.correlation_gui
            WHERE c.ma_chien_dich=? AND n.hanh_dong='NOTIFY_SEND' AND n.ket_qua='SUCCESS' AND n.sau='1'
            """).param(ma).query(Integer.class).single()).isEqualTo(1);
        String inbox = "/account/notifications";
        String tin = inbox + "/" + ma;
        mvc.perform(get(inbox).session(a.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("id=\"notify-unread\"")))
            .andDo(result -> assertThat(result.getResponse().getContentAsString()).containsSubsequence(
                "class=\"page-breadcrumb\"", "href=\"/\">Trang chủ</a>", "href=\"/account\">Tài khoản</a>",
                "aria-current=\"page\">Thông báo</li>"));
        mvc.perform(get(tin).session(a.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("&lt;b&gt;Khuyến mãi&lt;/b&gt;")))
            .andDo(result -> assertThat(result.getResponse().getContentAsString()).containsSubsequence(
                "class=\"page-breadcrumb\"", "href=\"/account\">Tài khoản</a>",
                "href=\"/account/notifications\">Thông báo</a>", "aria-current=\"page\">Chi tiết</li>"));
        mvc.perform(get("/account/notification-preferences").session(a.session())).andExpect(status().isOk())
            .andDo(result -> assertThat(result.getResponse().getContentAsString()).containsSubsequence(
                "class=\"page-breadcrumb\"", "href=\"/account\">Tài khoản</a>",
                "href=\"/account/notifications\">Thông báo</a>", "aria-current=\"page\">Cài đặt thông báo</li>"));
        mvc.perform(get(tin + "/open").session(a.session())).andExpect(redirectedUrl("/products"));
        mvc.perform(get(tin).session(c.session())).andExpect(status().isNotFound());
        mvc.perform(get(tin + "/open").session(c.session())).andExpect(status().isNotFound());
        mvc.perform(post(tin + "/read").session(c.session()).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post(tin + "/read").session(a.session())).andExpect(status().isForbidden());
        mvc.perform(post(tin + "/read").session(a.session()).with(csrf())).andExpect(redirectedUrl(tin));
        var docLuc = ngayDoc(ma, a.id());
        mvc.perform(post(tin + "/read").session(a.session()).with(csrf())).andExpect(redirectedUrl(tin));
        assertThat(ngayDoc(ma, a.id())).isNotNull().isEqualTo(docLuc);
        mvc.perform(get(inbox).session(a.session())).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("id=\"notify-unread\""))));
    }

    @Test
    void toanBoCustomerRollbackVaGuiLai() throws Exception {
        var admin = taiKhoan("ADMIN");
        var customer = taiKhoan("CUSTOMER");
        String url = tao(admin, "ALL_ACTIVE", "");
        String ma = url.substring(url.lastIndexOf('/') + 1);
        var truoc = xem(admin, url);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            assertThat(gui(admin, url, truoc.phienBan())).isEqualTo(truoc.soNguoiNhan());
            throw new IllegalStateException("rollback fixture");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(soDaGui(ma)).isZero();
        assertThat(gui(admin, url, truoc.phienBan())).isEqualTo(truoc.soNguoiNhan());
        assertThat(soDaGui(ma)).isEqualTo(truoc.soNguoiNhan());
        mvc.perform(get("/account/notifications/" + ma).session(customer.session())).andExpect(status().isOk());
    }

    @Test
    void chanDichNgoaiVaCustomerKhongDuocSoan() throws Exception {
        var admin = taiKhoan("ADMIN");
        var customer = taiKhoan("CUSTOMER");
        mvc.perform(get("/admin/notifications").session(admin.session())).andExpect(status().isOk());
        mvc.perform(get("/admin/notifications").session(customer.session())).andExpect(status().isForbidden());
        mvc.perform(post("/admin/notifications").session(admin.session()).with(csrf())
            .param("tieuDe", "Fixture").param("noiDung", "Fixture")
            .param("kieuNguoiNhan", "ALL_ACTIVE").param("duongDan", "//example.invalid"))
            .andExpect(content().string(containsString("Chỉ dùng đường dẫn danh sách hoặc chi tiết sản phẩm.")));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "NOTIFY_BROWSER_SCRIPT", matches = ".+")
    void webKitSoanGuiVaDocHaiTabKhongJs() throws Exception {
        var admin = taiKhoan("ADMIN");
        var chu = taiKhoan("CUSTOMER");
        // The voucher browser scenario selects two distinct products on a fresh database.
        taoSku();
        taoSku();
        var runner = new ProcessBuilder("node", System.getenv("NOTIFY_BROWSER_SCRIPT"),
            "http://127.0.0.1:" + port, Long.toString(chu.id()));
        for (var acc : Map.of("NOTIFY_ADMIN", admin.id(), "NOTIFY_CUSTOMER", chu.id()).entrySet()) {
            runner.environment().put(acc.getKey(), jdbc.sql("SELECT email FROM nguoi_dung WHERE ma_nguoi_dung=?")
                .param(acc.getValue()).query(String.class).single());
        }
        runner.environment().put("NOTIFY_PASS", password);
        var process = runner.redirectErrorStream(true).start();
        try {
            assertThat(process.waitFor(85, TimeUnit.SECONDS)).isTrue();
            var output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(process.exitValue()).withFailMessage("%s", output).isZero();
            assertThat(output).contains("[NOTIFY WebKit] PASS");
            System.out.print(output);
        } finally {
            process.destroyForcibly();
        }
    }

    private String tao(TaiKhoan admin, String kieu, String ds) throws Exception {
        return mvc.perform(post("/admin/notifications").session(admin.session()).with(csrf()).param("tieuDe", "Fixture")
            .param("noiDung", "<b>Khuyến mãi</b>").param("duongDan", "/products")
            .param("kieuNguoiNhan", kieu).param("danhSachMa", ds))
            .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
    }

    private XemTruoc xem(TaiKhoan admin, String url) throws Exception {
        return (XemTruoc) mvc.perform(get(url).session(admin.session())).andExpect(status().isOk())
            .andReturn().getModelAndView().getModel().get("trang");
    }

    private long gui(TaiKhoan admin, String url, String phienBan) {
        var truoc = SecurityContextHolder.getContext();
        SecurityContextHolder.setContext((SecurityContext) admin.session().getAttribute("SPRING_SECURITY_CONTEXT"));
        try {
            return thongBao.gui(UUID.fromString(url.substring(url.lastIndexOf('/') + 1)), phienBan);
        } finally {
            SecurityContextHolder.setContext(truoc);
        }
    }

    private long soDaGui(String ma) {
        return jdbc.sql("SELECT COUNT(*) FROM thong_bao_nguoi_dung WHERE ma_chien_dich=?").param(ma).query(Long.class).single();
    }

    private LocalDateTime ngayDoc(String ma, long customer) {
        return jdbc.sql("SELECT ngay_doc FROM thong_bao_nguoi_dung WHERE ma_chien_dich=? AND ma_nguoi_dung=?")
            .params(ma, customer).query(LocalDateTime.class).single();
    }
}
