package com.beautyshop.integration;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.beautyshop.payment.MomoGateway;
import com.beautyshop.payment.Momo_Settings;
import com.beautyshop.repository.DonHangCatalog_Repository;
import com.beautyshop.service.HoanTien_Service;
import com.beautyshop.service.Momo_Facade;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"app.payment.momo.enabled=true", "app.payment.momo.mode=mock", "spring.task.scheduling.enabled=false",
        "app.refund.cod-verification-enabled=true"})
@AutoConfigureMockMvc(print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
class HoanTien_MariaDb_Test extends DoiTraFixture {
    @Autowired HoanTien_Service hoanTien;
    @Autowired Momo_Facade momo;
    @Autowired Momo_Settings settings;
    @Autowired DonHangCatalog_Repository catalog;
    @Autowired TransactionTemplate tx;
    @LocalServerPort int port;

    @BeforeEach
    void khoiTaoNguonChungTuFixture() {
        jdbc.sql("""
            CREATE TABLE IF NOT EXISTS refund_evidence.refund_fixture_chi (
                ma_yeu_cau_hoan CHAR(36), ma_chung_tu VARCHAR(80), ma_lan_thanh_toan BIGINT, ma_nguoi_nhan BIGINT,
                so_tien DECIMAL(15,0), tien_te VARCHAR(3), trang_thai VARCHAR(21), nguon VARCHAR(20), ngay_thuc_chi DATETIME(6)
            )
            """).update();
        jdbc.sql("CREATE OR REPLACE VIEW refund_evidence.chung_tu_thuc_chi_cod AS SELECT * FROM refund_evidence.refund_fixture_chi")
            .update();
    }

    @Test
    void codDaThuChoDoiSoatReplayVaKiemQuyenCsrf() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var khac = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = daThu(chu);
        var sku = taoSku();
        themMuc(don, sku.id());
        long voucher = voucher(don, "CONSUMED");
        long lan = lan(don);
        String url = "/admin/orders/" + don + "/refunds";
        String customerUrl = "/orders/" + don + "/refunds";
        var khoa = UUID.randomUUID();
        mvc.perform(post(url).session(admin.session())).andExpect(status().isForbidden());
        mvc.perform(post(url).session(chu.session()).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(url).session(admin.session()).with(csrf()).param("khoa", "invalid"))
            .andExpect(status().isBadRequest());
        mvc.perform(get(customerUrl).session(khac.session())).andExpect(status().isNotFound());
        mvc.perform(get(url).session(admin.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(post(url).session(admin.session()).with(csrf()).param("maLan", Long.toString(lan))
            .param("khoa", khoa.toString())).andExpect(redirectedUrl(url)).andExpect(flash().attributeExists("message"));
        String ma = tao(admin, don, lan, khoa);
        assertThat(ma).isEqualTo(tao(admin, don, lan, khoa));
        assertThat(nghiaVu(lan)).isEqualTo("PENDING/COD_RECORDED/100000");
        assertThat(jdbc.sql("""
            SELECT COUNT(*) FROM nhat_ky_quan_tri a JOIN so_hoan_tien h USING(correlation_id)
            WHERE a.hanh_dong='REFUND_REQUEST' AND a.ket_qua='SUCCESS' AND a.ma_doi_tuong=?
                AND h.ma_nguoi_tao=? AND h.ma_nguoi_cap_nhat=h.ma_nguoi_tao AND h.ngay_tao=h.ngay_cap_nhat
            """).params(don, admin.id()).query(Integer.class).single()).isEqualTo(1);
        mvc.perform(get(customerUrl).session(chu.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("Đang chờ xử lý và đối soát")))
            .andExpect(content().string(not(containsString(khoa.toString()))))
            .andExpect(content().string(not(containsString("name=\"maLan\""))));
        assertThat(ton(sku.id())).isEqualTo(10);
        assertThat(trangThaiPhieu(don, voucher)).isEqualTo("CONSUMED/1/0");
        assertThat(trangThaiDon(don)).isEqualTo("DELIVERED");
        assertThat(trangThaiAttempt(lan)).isEqualTo("PAID");
        assertThat(catalog.dem(DonHangCatalog_Repository.PhamVi.BIEN_THE, sku.id())).containsEntry(sku.id(), 1L);
    }

    @Test
    void haiAdminKhacKhoaMotAttemptVaKhoaDungLaiChoDonKhac() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var a = taiKhoan("ADMIN");
        var b = taiKhoan("ADMIN");
        long don = daThu(chu);
        long lan = lan(don);
        UUID khoaA = UUID.randomUUID();
        UUID khoaB = UUID.randomUUID();
        var status = songSong(() -> maHttp(() -> tao(a, don, lan, khoaA)),
            () -> maHttp(() -> tao(b, don, lan, khoaB)));
        assertThat(status).containsExactlyInAnyOrder(200, 409);
        assertThat(nghiaVu(lan)).isEqualTo("PENDING/COD_RECORDED/100000");
        long donKhac = daThu(chu);
        long lanKhac = lan(donKhac);
        UUID khoaDaDung = status.getFirst() == 200 ? khoaA : khoaB;
        assertThat(maHttp(() -> tao(a, donKhac, lanKhac, khoaDaDung))).isEqualTo(409);
        assertThat(nghiaVu(lanKhac)).isNull();
        UUID khoaChung = UUID.randomUUID();
        long donThuBa = daThu(chu);
        long lanThuBa = lan(donThuBa);
        assertThat(songSong(() -> maHttp(() -> tao(a, donKhac, lanKhac, khoaChung)),
            () -> maHttp(() -> tao(b, donThuBa, lanThuBa, khoaChung)))).containsExactlyInAnyOrder(200, 409);
    }

    @Test
    void cungKhoaDongThoiTraCungMaVaThuLaiKhiMatPhanHoi() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = daThu(chu);
        long lan = lan(don);
        UUID khoa = UUID.randomUUID();
        var ma = songSong(() -> tao(admin, don, lan, khoa), () -> tao(admin, don, lan, khoa));
        assertThat(ma.getFirst()).isEqualTo(ma.getLast()).isEqualTo(tao(admin, don, lan, khoa));
        assertThat(nghiaVu(lan)).isEqualTo("PENDING/COD_RECORDED/100000");
        assertThat(maHttp(() -> tao(admin, don, lan, UUID.randomUUID()))).isEqualTo(409);
    }

    @Test
    void rollbackGiuLedgerVaAuditNguyenTu() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = daThu(chu);
        long lan = lan(don);
        var khoa = UUID.randomUUID();
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            tao(admin, don, lan, khoa);
            assertThat(nghiaVu(lan)).startsWith("PENDING");
            throw new IllegalStateException("fixture rollback");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(nghiaVu(lan)).isNull();
        assertThat(jdbc.sql("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='REFUND_REQUEST' AND ma_doi_tuong=?")
            .param(don).query(Integer.class).single()).isZero();
        assertThat(tao(admin, don, lan, khoa)).isNotBlank();
    }

    @Test
    void mariaDbChanVuotTranSaiAttemptVaHaiNghiaVu() throws Exception {
        var admin = taiKhoan("ADMIN");
        var chu = taiKhoan("CUSTOMER");
        long don = daThu(chu);
        long lan = lan(don);
        assertThatThrownBy(() -> chen(lan, 100000, 100001, admin.id(), "PENDING", null))
            .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> chen(lan, 100001, 100001, admin.id(), "PENDING", null))
            .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> chen(lan, 100000, 100000, admin.id(), "SUCCEEDED", null))
            .isInstanceOf(DataAccessException.class);
        // Chỉ fixture SQL dùng trạng thái cuối để kiểm ràng buộc khi ngân sách đã dùng hết.
        chen(lan, 100000, 100000, admin.id(), "SUCCEEDED", "FIXTURE-ONLY");
        assertThatThrownBy(() -> chen(lan, 100000, 100000, admin.id(), "PENDING", null))
            .isInstanceOf(DataAccessException.class);
        assertThat(nghiaVu(lan)).isEqualTo("SUCCEEDED/COD_RECORDED/100000");
    }

    @Test
    void codChuaThuHuyDongThoiVaPaidThieuMocThuBiChan() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = taoDon(chu.id(), "PENDING_CONFIRMATION", 1);
        long lan = lan(don);
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='UNPAID' WHERE ma_lan_thanh_toan=?").param(lan).update();
        assertThat(songSong(() -> maHttp(() -> tao(admin, don, lan, UUID.randomUUID())), () -> {
            mvc.perform(post("/orders/" + don + "/cancel").session(chu.session()).with(csrf()))
                .andExpect(flash().attributeExists("message"));
            return 200;
        })).containsExactly(409, 200);
        assertThat(trangThaiDon(don)).isEqualTo("CANCELLED");
        assertThat(nghiaVu(lan)).isNull();
        long thieuMoc = taoDon(chu.id(), "DELIVERED", 1);
        assertThat(maHttp(() -> tao(admin, thieuMoc, lan(thieuMoc), UUID.randomUUID()))).isEqualTo(409);
    }

    @Test
    void haiHoSoChiTaoYeuCauKhiDuVaBaoGomPhiThucTra() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = daThu(chu);
        ghiPhiGiaoMau(don);
        var sku = taoSku();
        var muc = themMuc(don, sku.id());
        long a = yeuCauV20(chu.id(), don, doiTra(muc, 1));
        long b = yeuCauV20(chu.id(), don, doiTra(muc, 1));
        String urlA = nhanVaKiem(a, admin, true);
        String urlB = nhanVaKiem(b, admin, false);
        String hoan = "/admin/orders/" + don + "/refunds";
        mvc.perform(get(hoan).session(admin.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("Chưa có dòng nhận đã xác nhận.")))
            .andExpect(content().string(containsString("Đối chiếu 0/2")));
        chotKien(a, urlA, admin);
        mvc.perform(get(hoan).session(admin.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("href=\"" + urlA + "\"")))
            .andExpect(content().string(not(containsString("href=\"" + urlB + "\""))))
            .andExpect(content().string(containsString("Chưa đủ bao phủ")))
            .andExpect(content().string(not(containsString("Số tiền hoàn toàn phần"))));
        assertThat(maHttp(() -> tao(admin, don, lan(don), UUID.randomUUID()))).isEqualTo(409);
        chotKien(b, urlB, admin);
        var ngay = jdbc.sql("SELECT ngay_yeu_cau FROM yeu_cau_doi_tra WHERE ma_yeu_cau_doi_tra=?")
            .param(b).query(java.time.LocalDateTime.class).single();
        jdbc.sql("UPDATE yeu_cau_doi_tra SET ngay_yeu_cau=? WHERE ma_yeu_cau_doi_tra=?").params(ngay.plusDays(8), b).update();
        assertThat(maHttp(() -> tao(admin, don, lan(don), UUID.randomUUID()))).isEqualTo(409);
        jdbc.sql("UPDATE yeu_cau_doi_tra SET ngay_yeu_cau=? WHERE ma_yeu_cau_doi_tra=?").params(ngay, b).update();
        mvc.perform(get(hoan).session(admin.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("href=\"" + urlB + "\"")))
            .andExpect(content().string(containsString("Dòng đơn #" + muc)))
            .andExpect(content().string(containsString("Thực nhận 1 · Đủ bán 0 · Đã mở 1")))
            .andExpect(content().string(containsString("Đủ điều kiện hoàn toàn phần.")))
            .andExpect(content().string(containsString("Phí giao đã trả sau voucher")));
        mvc.perform(get("/orders/" + don + "/refunds").session(chu.session())).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("Đối chiếu kiểm định hàng trả"))))
            .andExpect(content().string(not(containsString("Đối chiếu chứng từ COD"))));
        assertThat(tao(admin, don, lan(don), UUID.randomUUID())).isNotBlank();
        assertThat(nghiaVu(lan(don))).isEqualTo("PENDING/COD_RECORDED/115000");
        assertThat(sauMua.danhSachDoiTraCuaDon(chu.id(), don)).hasSize(2);
        assertThat(List.of(a, b)).doesNotHaveDuplicates();
        assertThat(ton(sku.id())).isEqualTo(11);
        assertThat(trangThaiDon(don)).isEqualTo("DELIVERED");
    }

    @Test
    void cungAdminXacMinhCoChungTuVaReplayChiGhiAuditMotLan() throws Exception {
        var admin = taiKhoan("ADMIN");
        var chu = taiKhoan("CUSTOMER");
        long don = daThu(chu);
        long lan = lan(don);
        long hang = voucher(don, "CONSUMED");
        long ship = voucher(don, "CONSUMED", "VAN_CHUYEN");
        var ma = tao(admin, don, lan, UUID.randomUUID());
        chungTu(ma, "QA-" + UUID.randomUUID().toString().toUpperCase(), lan, chu.id(), 100000, "VND", "PAID_FINAL", "INDEPENDENT");
        String url = "/admin/orders/" + don + "/refunds/" + ma + "/verify-cod";
        mvc.perform(post(url).session(admin.session())).andExpect(status().isForbidden());
        mvc.perform(post(url).session(chu.session()).with(csrf())).andExpect(status().isForbidden());
        String trangAdmin = "/admin/orders/" + don + "/refunds";
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(redirectedUrl(trangAdmin))
            .andExpect(flash().attributeExists("message"));
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(redirectedUrl(trangAdmin))
            .andExpect(flash().attributeExists("message"));
        assertThat(nghiaVu(lan)).isEqualTo("SUCCEEDED/COD_RECORDED/100000");
        assertThat(jdbc.sql("""
            SELECT COUNT(*) FROM nhat_ky_quan_tri a JOIN so_hoan_tien h USING(correlation_id)
            WHERE h.ma_yeu_cau_hoan=? AND a.hanh_dong='REFUND_COD_VERIFY' AND a.ket_qua='SUCCESS'
                AND a.ma_nguoi_thuc_hien=h.ma_nguoi_tao AND h.ma_nguoi_cap_nhat=h.ma_nguoi_tao
                AND h.ngay_thuc_chi IS NOT NULL
            """).param(ma).query(Integer.class).single()).isEqualTo(1);
        assertThat(trangThaiPhieu(don, hang)).isEqualTo("CONSUMED/1/0");
        assertThat(trangThaiPhieu(don, ship)).isEqualTo("CONSUMED/1/0");
        mvc.perform(get("/orders/" + don + "/refunds").session(chu.session())).andExpect(status().isOk())
            .andExpect(content().string(containsString("Đã hoàn tiền")))
            .andExpect(content().string(not(containsString("Đối chiếu chứng từ COD"))));
    }

    @Test
    void thuLaiGiuPendingKhiNguonLoiMockHoacChungTuKhongKhop() throws Exception {
        var admin = taiKhoan("ADMIN");
        var chu = taiKhoan("CUSTOMER");
        long don = daThu(chu);
        long lan = lan(don);
        var ma = tao(admin, don, lan, UUID.randomUUID());
        String ref = "QA-" + UUID.randomUUID().toString().toUpperCase();
        String url = "/admin/orders/" + don + "/refunds/" + ma + "/verify-cod";
        jdbc.sql("DROP VIEW refund_evidence.chung_tu_thuc_chi_cod").update();
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
        khoiTaoNguonChungTuFixture();
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
        for (var fields : List.of(
            new Object[] {lan, chu.id(), 100000L, "VND", "PENDING", "INDEPENDENT"},
            new Object[] {lan, chu.id(), 100000L, "VND", "PAID_FINAL", "MOCK"},
            new Object[] {lan, chu.id(), 99999L, "VND", "PAID_FINAL", "INDEPENDENT"},
            new Object[] {lan + 1, chu.id(), 100000L, "VND", "PAID_FINAL", "INDEPENDENT"},
            new Object[] {lan, chu.id() + 1, 100000L, "VND", "PAID_FINAL", "INDEPENDENT"},
            new Object[] {lan, chu.id(), 100000L, "USD", "PAID_FINAL", "INDEPENDENT"})) {
            chungTu(ma, ref, (long) fields[0], (long) fields[1], (long) fields[2],
                (String) fields[3], (String) fields[4], (String) fields[5]);
            mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
            assertThat(nghiaVu(lan)).isEqualTo("PENDING/COD_RECORDED/100000");
            jdbc.sql("DELETE FROM refund_evidence.refund_fixture_chi WHERE ma_yeu_cau_hoan=?").param(ma).update();
        }
        chungTu(ma, ref, lan, chu.id(), 100000, "VND", "PAID_FINAL", "INDEPENDENT");
        jdbc.sql("UPDATE refund_evidence.refund_fixture_chi SET ngay_thuc_chi=UTC_TIMESTAMP(6)+INTERVAL 1 DAY WHERE ma_yeu_cau_hoan=?")
            .param(ma).update();
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
        jdbc.sql("UPDATE refund_evidence.refund_fixture_chi SET ngay_thuc_chi=UTC_TIMESTAMP(6) WHERE ma_yeu_cau_hoan=?")
            .param(ma).update();
        jdbc.sql("""
            CREATE OR REPLACE VIEW refund_evidence.chung_tu_thuc_chi_cod AS
            SELECT ma_yeu_cau_hoan, ma_chung_tu, ma_lan_thanh_toan, ma_nguoi_nhan,
                   so_tien + SLEEP(4) AS so_tien, tien_te, trang_thai, nguon, ngay_thuc_chi
            FROM refund_evidence.refund_fixture_chi
            """).update();
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
        assertThat(nghiaVu(lan)).startsWith("PENDING");
        assertThat(jdbc.sql("""
            SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE ma_doi_tuong=? AND hanh_dong='REFUND_COD_CHECK'
              AND ly_do='EVIDENCE_UNAVAILABLE'
            """).param(don).query(Integer.class).single()).isEqualTo(2);
        khoiTaoNguonChungTuFixture();
        chungTu(ma, ref, lan, chu.id(), 100000, "VND", "PAID_FINAL", "INDEPENDENT");
        mvc.perform(post(url).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
        assertThat(nghiaVu(lan)).startsWith("PENDING");
    }

    @Test
    void haiYeuCauDongThoiCungChungTuChiMotYeuCauThanhCong() throws Exception {
        var a = taiKhoan("ADMIN");
        var b = taiKhoan("ADMIN");
        var chu = taiKhoan("CUSTOMER");
        long donA = daThu(chu);
        long donB = daThu(chu);
        long lanA = lan(donA);
        long lanB = lan(donB);
        String maA = tao(a, donA, lanA, UUID.randomUUID());
        String maB = tao(b, donB, lanB, UUID.randomUUID());
        String ref = "QA-" + UUID.randomUUID().toString().toUpperCase();
        chungTu(maA, ref, lanA, chu.id(), 100000, "VND", "PAID_FINAL", "INDEPENDENT");
        chungTu(maB, ref, lanB, chu.id(), 100000, "VND", "PAID_FINAL", "INDEPENDENT");
        assertThat(songSong(() -> xacMinh(a, donA, maA), () -> xacMinh(b, donB, maB)))
            .containsExactlyInAnyOrder(true, false);
        assertThat(List.of(nghiaVu(lanA), nghiaVu(lanB)))
            .containsExactlyInAnyOrder("SUCCEEDED/COD_RECORDED/100000", "PENDING/COD_RECORDED/100000");
    }

    @Test
    void xacMinhCodRollbackCungAuditVaChanPhienAdminCu() throws Exception {
        var admin = taiKhoan("ADMIN");
        var chu = taiKhoan("CUSTOMER");
        long don = daThu(chu);
        long lan = lan(don);
        String ma = tao(admin, don, lan, UUID.randomUUID());
        chungTu(ma, "QA-" + UUID.randomUUID().toString().toUpperCase(), lan, chu.id(), 100000, "VND", "PAID_FINAL", "INDEPENDENT");
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            assertThat(xacMinh(admin, don, ma)).isTrue();
            throw new IllegalStateException("fixture rollback");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(nghiaVu(lan)).startsWith("PENDING");
        assertThat(jdbc.sql("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='REFUND_COD_VERIFY' AND ma_doi_tuong=?")
            .param(don).query(Integer.class).single()).isZero();
        jdbc.sql("UPDATE nguoi_dung SET phien_ban_xac_thuc=phien_ban_xac_thuc+1 WHERE ma_nguoi_dung=?")
            .param(admin.id()).update();
        assertThatThrownBy(() -> xacMinh(admin, don, ma)).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    private boolean xacMinh(TaiKhoan admin, long don, String ma) {
        var truoc = SecurityContextHolder.getContext();
        SecurityContextHolder.setContext((SecurityContext) admin.session().getAttribute("SPRING_SECURITY_CONTEXT"));
        try {
            return hoanTien.xacMinhCod(don, UUID.fromString(ma));
        } finally {
            SecurityContextHolder.setContext(truoc);
        }
    }

    private void chungTu(String ma, String ref, long lan, long nguoiNhan, long tien, String tienTe, String status, String nguon) {
        jdbc.sql("""
            INSERT INTO refund_evidence.refund_fixture_chi VALUES (?,?,?,?,?,?,?,?,UTC_TIMESTAMP(6))
            """).params(ma, ref, lan, nguoiNhan, tien, tienTe, status, nguon).update();
    }

    private void ghiPhiGiaoMau(long don) {
        jdbc.sql("UPDATE don_hang SET phi_chuan=25000,giam_van_chuyen=10000,phi_van_chuyen=15000,tong_thanh_toan=115000 WHERE ma_don_hang=?")
            .param(don).update();
        jdbc.sql("UPDATE lan_thanh_toan SET so_tien=115000 WHERE ma_don_hang=?").param(don).update();
    }

    private String nhanVaKiem(long hoSo, TaiKhoan admin, boolean duBan) throws Exception {
        String url = "/admin/returns/" + hoSo;
        mvc.perform(lenh(url + "/status", admin, 0).param("status", "APPROVED"))
            .andExpect(flash().attributeExists("message"));
        long dongTra = sauMua.chiTiet(hoSo, null).muc().getFirst().ma();
        mvc.perform(lenh(url + "/receive", admin, 1).param("thamChieu", UUID.randomUUID().toString())
            .param("soLuong[" + dongTra + "]", "1")).andExpect(flash().attributeExists("message"));
        long dong = jdbc.sql("SELECT ma_dong_nhan FROM dong_nhan_doi_tra WHERE ma_dong_tra=?")
            .param(dongTra).query(Long.class).single();
        mvc.perform(lenh(url + "/inspect", admin, 2).param("dong", Long.toString(dong))
            .param("duBan", duBan ? "1" : "0").param("daMo", duBan ? "0" : "1")
            .param("hong", "0").param("khac", "0").param("datChecklist", Boolean.toString(duBan)))
            .andExpect(flash().attributeExists("message"));
        return url;
    }

    private void chotKien(long hoSo, String url, TaiKhoan admin) throws Exception {
        long kien = jdbc.sql("""
            SELECT n.ma_kien FROM dong_nhan_doi_tra n JOIN chi_tiet_doi_tra d ON n.ma_dong_tra=d.ma_chi_tiet_doi_tra
            WHERE d.ma_yeu_cau_doi_tra=?
            """).param(hoSo).query(Long.class).single();
        mvc.perform(lenh(url + "/confirm", admin, 3).param("kien", Long.toString(kien)))
            .andExpect(flash().attributeExists("message"));
    }

    @Test
    void momoDenMuonCallbackLapVaGiuNguyenHangVaVoucherDangHeld() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = taoDon(chu.id(), "EXPIRED", 1);
        var sku = taoSku();
        themMuc(don, sku.id());
        long phieu = voucher(don, "HELD");
        jdbc.sql("""
            INSERT INTO tam_giu_ton_kho (ma_don_hang,ma_bien_the,so_luong,trang_thai,het_han_luc)
            VALUES (?,?,1,'HELD',TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 MINUTE)
            """).params(don, sku.id()).update();
        jdbc.sql("DELETE FROM lan_thanh_toan WHERE ma_don_hang=?").param(don).update();
        jdbc.sql("UPDATE don_hang SET phuong_thuc_thanh_toan='MOMO' WHERE ma_don_hang=?").param(don).update();
        var maDon = jdbc.sql("SELECT ma_don_hang_hien_thi FROM don_hang WHERE ma_don_hang=?")
            .param(don).query(String.class).single();
        var req = new MomoGateway.Request(don, maDon, UUID.randomUUID().toString(), 100000);
        jdbc.sql("""
            INSERT INTO lan_thanh_toan (ma_don_hang,ma_yeu_cau,cong_thanh_toan,so_tien,trang_thai)
            VALUES (?,?,'MOMO_MOCK',100000,'PENDING')
            """).params(don, req.requestId()).update();
        long lan = lan(don);
        assertThat(maHttp(() -> tao(admin, don, lan, UUID.randomUUID()))).isEqualTo(409);
        var ipn = settings.moPhong(req, 0);
        momo.nhanIPN(ipn);
        assertThat(trangThaiAttempt(lan)).isEqualTo("REFUND_PENDING");
        UUID khoa = UUID.randomUUID();
        var ketQua = songSong(() -> tao(admin, don, lan, khoa), () -> {
            momo.nhanIPN(ipn);
            return tao(admin, don, lan, khoa);
        });
        assertThat(ketQua.getFirst()).isEqualTo(ketQua.getLast());
        assertThat(nghiaVu(lan)).isEqualTo("PENDING/MOCK/100000");
        assertThat(trangThaiPhieu(don, phieu)).isEqualTo("HELD/0/1");
        assertThat(trangThaiDon(don)).isEqualTo("EXPIRED");
        assertThat(trangThaiAttempt(lan)).isEqualTo("REFUND_PENDING");
        assertThat(ton(sku.id())).isEqualTo(10);
        assertThat(jdbc.sql("SELECT trang_thai FROM tam_giu_ton_kho WHERE ma_don_hang=?").param(don)
            .query(String.class).single()).isEqualTo("HELD");
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REFUND_BROWSER_SCRIPT", matches = ".+")
    void webKitRefundSsr() throws Exception {
        var chu = taiKhoan("CUSTOMER");
        var khac = taiKhoan("CUSTOMER");
        var admin = taiKhoan("ADMIN");
        long don = daThu(chu);
        long unpaid = taoDon(chu.id(), "PENDING_CONFIRMATION", 1);
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='UNPAID' WHERE ma_don_hang=?").param(unpaid).update();
        long donXemThu = daThu(chu);
        ghiPhiGiaoMau(donXemThu);
        long muc = themMuc(donXemThu, taoSku().id());
        long a = yeuCauV20(chu.id(), donXemThu, doiTra(muc, 1));
        long b = yeuCauV20(chu.id(), donXemThu, doiTra(muc, 1));
        chotKien(a, nhanVaKiem(a, admin, true), admin);
        chotKien(b, nhanVaKiem(b, admin, false), admin);
        long lanXem = lan(donXemThu);
        String maHoan = tao(admin, donXemThu, lanXem, UUID.randomUUID());
        chungTu(maHoan, "QA-WEB-" + UUID.randomUUID().toString().toUpperCase(), lanXem, chu.id(), 115000,
            "VND", "PAID_FINAL", "INDEPENDENT");
        var runner = new ProcessBuilder("node", System.getenv("REFUND_BROWSER_SCRIPT"),
            "http://127.0.0.1:" + port, Long.toString(don), Long.toString(unpaid), Long.toString(donXemThu));
        for (var entry : Map.of("REFUND_CUSTOMER", chu.id(), "REFUND_OTHER", khac.id(), "REFUND_ADMIN", admin.id()).entrySet()) {
            runner.environment().put(entry.getKey(), jdbc.sql("SELECT email FROM nguoi_dung WHERE ma_nguoi_dung=?")
                .param(entry.getValue()).query(String.class).single());
        }
        runner.environment().put("REFUND_PASS", password);
        var process = runner.redirectErrorStream(true).start();
        try {
            assertThat(process.waitFor(100, TimeUnit.SECONDS)).isTrue();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(process.exitValue()).withFailMessage("%s", output).isZero();
            assertThat(output).contains("[REFUND WebKit] PASS");
            assertThat(nghiaVu(lanXem)).isEqualTo("SUCCEEDED/COD_RECORDED/115000");
            System.out.print(output);
        } finally {
            process.destroyForcibly();
        }
    }

    private <T> List<T> songSong(Callable<T> a, Callable<T> b) throws Exception {
        var batDau = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var x = pool.submit(() -> { batDau.await(); return a.call(); });
            var y = pool.submit(() -> { batDau.await(); return b.call(); });
            batDau.countDown();
            return List.of(x.get(20, TimeUnit.SECONDS), y.get(20, TimeUnit.SECONDS));
        }
    }

    private int maHttp(Callable<String> viec) throws Exception {
        try {
            viec.call();
            return 200;
        } catch (ResponseStatusException e) {
            return e.getStatusCode().value();
        }
    }

    private String tao(TaiKhoan admin, long don, long lan, UUID khoa) {
        var truoc = SecurityContextHolder.getContext();
        SecurityContextHolder.setContext((SecurityContext) admin.session().getAttribute("SPRING_SECURITY_CONTEXT"));
        try {
            return hoanTien.tao(don, lan, khoa);
        } finally {
            SecurityContextHolder.setContext(truoc);
        }
    }

    private long daThu(TaiKhoan chu) {
        long don = taoDon(chu.id(), "DELIVERED", 1);
        jdbc.sql("UPDATE lan_thanh_toan SET ngay_thanh_toan=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma_don_hang=?").param(don).update();
        return don;
    }

    @Test
    void soTienThangThuVaThangHoanDocLap() throws Exception {
        var thongKe = new com.beautyshop.repository.ThongKe_Repository(jdbc);
        var khach=taiKhoan("CUSTOMER"); var admin=taiKhoan("ADMIN");
        long don=daThu(khach), lan=lan(don);
        jdbc.sql("UPDATE lan_thanh_toan SET so_tien=999000,ngay_thanh_toan='2001-11-15' WHERE ma_lan_thanh_toan=?").param(lan).update();
        var thang11=java.time.LocalDate.of(2001,11,1).atStartOfDay();
        var thang12=thang11.plusMonths(1); var thang1=thang12.plusMonths(1);
        assertThat(thongKe.dongTien(thang11,thang12).getFirst().rong()).isEqualByComparingTo("999000");
        chen(lan,999000,999000,admin.id(),"PENDING",null);
        jdbc.sql("UPDATE so_hoan_tien SET ngay_tao='2001-12-15',ngay_thuc_chi=NULL WHERE ma_lan_thanh_toan=?").param(lan).update();
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='REFUND_PENDING' WHERE ma_lan_thanh_toan=?").param(lan).update();
        assertThat(thongKe.dongTien(thang11,thang12).getFirst().thu()).isEqualByComparingTo("999000");
        var cho=thongKe.dongTien(thang12,thang1).getFirst();
        assertThat(cho.cho()).isEqualByComparingTo("999000");
        assertThat(cho.rong()).isEqualByComparingTo("0");
        jdbc.sql("UPDATE so_hoan_tien SET trang_thai='FAILED' WHERE ma_lan_thanh_toan=?").param(lan).update();
        assertThat(thongKe.dongTien(thang12,thang1)).isEmpty();
        jdbc.sql("UPDATE so_hoan_tien SET trang_thai='SUCCEEDED',ma_chung_tu=?,ngay_thuc_chi='2001-12-20' WHERE ma_lan_thanh_toan=?")
            .params(UUID.randomUUID().toString(),lan).update();
        var hoan=thongKe.dongTien(thang12,thang1).getFirst();
        assertThat(hoan.rong()).isEqualByComparingTo("-999000");
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='REFUNDED' WHERE ma_lan_thanh_toan=?").param(lan).update();
        assertThat(thongKe.dongTien(thang11,thang12).getFirst().rong().add(hoan.rong())).isZero();

        // Báo cáo đối chiếu thử đủ ba trạng thái trên cùng ngày thu, giờ VN.
        jdbc.sql("UPDATE so_hoan_tien SET ngay_thuc_chi='2001-11-15' WHERE ma_lan_thanh_toan=?").param(lan).update();
        var cungNgay=thongKe.dongTien(thang11,thang12).getFirst();
        assertThat(cungNgay.thu()).isEqualByComparingTo("999000");
        assertThat(cungNgay.hoan()).isEqualByComparingTo("999000");
        assertThat(cungNgay.rong()).isZero();
    }

    private long lan(long don) {
        return jdbc.sql("SELECT ma_lan_thanh_toan FROM lan_thanh_toan WHERE ma_don_hang=?").param(don).query(Long.class).single();
    }

    private String nghiaVu(long lan) {
        return jdbc.sql("""
            SELECT CONCAT(trang_thai,'/',nguon_thuc_thu,'/',so_tien_yeu_cau) FROM so_hoan_tien WHERE ma_lan_thanh_toan=?
            """).param(lan).query(String.class).optional().orElse(null);
    }

    private void chen(long lan, long thucThu, long yeuCau, long actor, String status, String chungTu) {
        jdbc.sql("""
            INSERT INTO so_hoan_tien (ma_yeu_cau_hoan,ma_lan_thanh_toan,cong_thanh_toan,so_tien_thuc_thu,so_tien_yeu_cau,
                trang_thai,nguon_thuc_thu,correlation_id,khoa_idempotency,ma_nguoi_tao,ma_nguoi_cap_nhat,
                ngay_tao,ngay_cap_nhat,ma_chung_tu,ngay_thuc_chi)
            VALUES (UUID(),?,'COD',?,?,?,'COD_RECORDED',UUID(),UUID(),?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))
            """).params(lan, thucThu, yeuCau, status, actor, actor).param(7, chungTu, java.sql.Types.VARCHAR).update();
    }

    private long voucher(long don, String trangThai) {
        return voucher(don, trangThai, "HANG");
    }

    private long voucher(long don, String trangThai, String slot) {
        long phieu = jdbc.sql("""
            INSERT INTO phieu_giam_gia (ma_ap_dung,loai_giam_gia,gia_tri_giam,gioi_han_su_dung,so_luot_da_dung,
                so_luot_tam_giu,bat_dau_luc,ket_thuc_luc) VALUES (UUID(),'FIXED',1000,3,?,?,NOW(),NOW()+INTERVAL 1 DAY)
            RETURNING ma_phieu_giam_gia
            """).params("CONSUMED".equals(trangThai) ? 1 : 0, "HELD".equals(trangThai) ? 1 : 0).query(Long.class).single();
        jdbc.sql("INSERT INTO tam_giu_phieu_giam_gia (ma_don_hang,ma_phieu_giam_gia,trang_thai,slot) VALUES (?,?,?,?)")
            .params(don, phieu, trangThai, slot).update();
        return phieu;
    }

    private String trangThaiPhieu(long don, long phieu) {
        return jdbc.sql("""
            SELECT CONCAT(g.trang_thai,'/',p.so_luot_da_dung,'/',p.so_luot_tam_giu)
            FROM tam_giu_phieu_giam_gia g JOIN phieu_giam_gia p USING (ma_phieu_giam_gia)
            WHERE g.ma_don_hang=? AND g.ma_phieu_giam_gia=?
            """).params(don, phieu).query(String.class).single();
    }

    private String trangThaiDon(long don) {
        return jdbc.sql("SELECT trang_thai FROM don_hang WHERE ma_don_hang=?").param(don).query(String.class).single();
    }

    private String trangThaiAttempt(long lan) {
        return jdbc.sql("SELECT trang_thai FROM lan_thanh_toan WHERE ma_lan_thanh_toan=?").param(lan).query(String.class).single();
    }
}
