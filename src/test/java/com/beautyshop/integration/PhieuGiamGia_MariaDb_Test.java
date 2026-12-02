package com.beautyshop.integration;

import com.beautyshop.repository.PhieuGiamGia_Repository;
import com.beautyshop.security.NguoiDungDetails_Service;
import com.beautyshop.service.PhieuGiamGia_Service;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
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
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "P01_MARIADB_TEST", matches = "true")
@QuanTriFixture
class PhieuGiamGia_MariaDb_Test {
    private static final String BASE = "/admin/vouchers";

    @Test
    @org.springframework.transaction.annotation.Transactional
    void goiYHaiSlotToiUuSauPhiShipVaGiuRiengTu() {
        String prefix = UUID.randomUUID().toString();
        long khach = jdbc.sql("""
            INSERT INTO nguoi_dung(email, ho_ten, vai_tro) VALUES (?, 'Fixture', 'CUSTOMER') RETURNING ma_nguoi_dung
            """).param(prefix + "@example.invalid").query(Long.class).single();
        long khac = jdbc.sql("""
            INSERT INTO nguoi_dung(email, ho_ten, vai_tro) VALUES (?, 'Fixture', 'CUSTOMER') RETURNING ma_nguoi_dung
            """).param("other-" + prefix + "@example.invalid").query(Long.class).single();
        String hang = prefix + "-H30";
        String lonHon = prefix + "-H35";
        String ship = prefix + "-S20";
        String rieng = prefix + "-PRIVATE";
        String dichKhac = prefix + "-TARGET";
        String hetLuot = prefix + "-SOLD";
        String hetHan = prefix + "-EXPIRED";
        String saiSanPham = prefix + "-PRODUCT";
        themGoiY(hang, "HANG", "FIXED", 30000, null, 0, true);
        themGoiY(lonHon, "HANG", "PERCENT", 10, 35000, 0, true);
        themGoiY(ship, "VAN_CHUYEN", "FIXED", 20000, null, 478000, true);
        themGoiY(rieng, "HANG", "FIXED", 100000, null, 0, false);
        long dich = themGoiY(dichKhac, "HANG", "FIXED", 120000, null, 0, true);
        jdbc.sql("INSERT INTO pham_vi_phieu_nguoi_dung VALUES (?,?)").params(dich, khac).update();
        long quota = themGoiY(hetLuot, "HANG", "FIXED", 140000, null, 0, true);
        jdbc.sql("UPDATE phieu_giam_gia SET so_luot_tam_giu = gioi_han_su_dung WHERE ma_phieu_giam_gia = ?")
            .param(quota).update();
        long quaHan = themGoiY(hetHan, "HANG", "FIXED", 170000, null, 0, true);
        jdbc.sql("UPDATE phieu_giam_gia SET ket_thuc_luc = UTC_TIMESTAMP(6) WHERE ma_phieu_giam_gia = ?")
            .param(quaHan).update();
        long phamVi = themGoiY(saiSanPham, "HANG", "FIXED", 190000, null, 0, true);
        long sanPham = themSanPham(themNhom("danh_muc"), themNhom("thuong_hieu"));
        jdbc.sql("INSERT INTO pham_vi_phieu_san_pham VALUES (?,?)").params(phamVi, sanPham).update();
        long quotaKhach = themGoiY(prefix + "-CUSTOMER-QUOTA", "HANG", "FIXED", 200000, null, 0, true);
        jdbc.sql("UPDATE phieu_giam_gia SET gioi_han_khach = 0 WHERE ma_phieu_giam_gia = ?").param(quotaKhach).update();
        var muc = List.of(new com.beautyshop.repository.GioHang_Repository.MucGio(
            1, "Fixture", "Fixture", new BigDecimal("510000"), 1, 1, "SKU", null, null, null));
        var goiY = phieuGiamGiaService.goiYCheckout(khach, muc);
        assertThat(goiY.hang()).isEqualTo(hang.toUpperCase(java.util.Locale.ROOT));
        assertThat(goiY.ship()).isEqualTo(ship.toUpperCase(java.util.Locale.ROOT));
        assertThat(goiY.baoGia().tong()).isEqualByComparingTo("485000");
        assertThat(goiY.luaChon()).extracting(PhieuGiamGia_Service.LuaChon::ma)
            .contains(hang.toUpperCase(java.util.Locale.ROOT), ship.toUpperCase(java.util.Locale.ROOT))
            .doesNotContain(rieng.toUpperCase(java.util.Locale.ROOT), dichKhac.toUpperCase(java.util.Locale.ROOT),
                hetLuot.toUpperCase(java.util.Locale.ROOT), hetHan.toUpperCase(java.util.Locale.ROOT),
                saiSanPham.toUpperCase(java.util.Locale.ROOT));
        assertThat(phieuGiamGiaService.xemGio(goiY.hang(), goiY.ship(), khach, muc)).isEqualTo(goiY.baoGia());
        for (String luaChonHang : List.of("", hang, lonHon)) {
            for (String luaChonShip : List.of("", ship)) {
                if (luaChonHang.equals(lonHon) && luaChonShip.equals(ship)) continue;
                assertThat(goiY.baoGia().tong())
                    .isLessThanOrEqualTo(phieuGiamGiaService.xemGio(luaChonHang, luaChonShip, khach, muc).tong());
            }
        }
        assertThatThrownBy(() -> phieuGiamGiaService.xemGio(lonHon, ship, khach, muc))
            .isInstanceOf(PhieuGiamGia_Service.MaVanChuyenKhongHopLe.class);
        assertThat(phieuGiamGiaService.xemGio(rieng, null, khach, muc).hang().soTien())
            .isEqualByComparingTo("100000");
    }

    private long themGoiY(String code, String slot, String loai, int gia, Integer tran, int toiThieu, boolean goiY) {
        return jdbc.sql("""
            INSERT INTO phieu_giam_gia (ma_ap_dung, slot, loai_giam_gia, gia_tri_giam, muc_giam_toi_da,
                don_toi_thieu, gioi_han_su_dung, bat_dau_luc, ket_thuc_luc, dang_hoat_dong, cho_phep_goi_y)
            VALUES (?, ?, ?, ?, ?, ?, 1, UTC_TIMESTAMP() - INTERVAL 1 DAY, UTC_TIMESTAMP() + INTERVAL 1 DAY, TRUE, ?)
            RETURNING ma_phieu_giam_gia
            """).params(code.toUpperCase(java.util.Locale.ROOT), slot, loai, gia, tran, toiThieu, goiY)
            .query(Long.class).single();
    }

    private PhieuGiamGia_Service.GiamGia xemTruoc(String code, BigDecimal amount) {
        var line = new com.beautyshop.repository.GioHang_Repository.MucGio(1,"","",amount,1,1,"",null,null,null);
        return phieuGiamGiaService.xemGio(code,null,null,java.util.List.of(line)).hang();
    }
    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired PhieuGiamGia_Repository repository;
    @Autowired PhieuGiamGia_Service phieuGiamGiaService;
    @Autowired NguoiDungDetails_Service nguoiDungDetails;
    @Autowired PlatformTransactionManager transactionManager;

    private long themNhom(String bang) {
        return jdbc.sql("INSERT INTO " + bang + " (ten_" + bang + ",duong_dan) VALUES ('QA',?) RETURNING ma_" + bang)
            .param(UUID.randomUUID().toString()).query(Long.class).single();
    }

    private long themSanPham(long danhMuc, long thuongHieu) {
        return jdbc.sql("""
            INSERT INTO san_pham(ma_danh_muc,ma_thuong_hieu,ten_san_pham,duong_dan)
            VALUES (?,?,'Son QA',?) RETURNING ma_san_pham
            """).params(danhMuc, thuongHieu, UUID.randomUUID().toString()).query(Long.class).single();
    }

    private void kiemTraPhamVi(String sp, String dm, String th, Long... mongDoi) {
        var pv = phieuGiamGiaService.xemPhamVi(sp, dm, th);
        assertThat(pv.sanPham()).isEqualTo(mongDoi.length);
        assertThat(pv.danhSach()).extracting(PhieuGiamGia_Repository.TheSanPham::ma)
            .containsExactlyInAnyOrder(mongDoi);
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void maTranPhamViVaCheckout() throws Exception {
        var admin = SecurityContextHolder.getContext().getAuthentication();
        long son = themNhom("danh_muc"), kem = themNhom("danh_muc");
        long dior = themNhom("thuong_hieu"), loreal = themNhom("thuong_hieu");
        long a = themSanPham(son, dior), b = themSanPham(son, loreal), c = themSanPham(kem, dior);
        for (int ton : List.of(0, 2)) {
            jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES (?,?,'Son',10000,?)")
                .params(a, UUID.randomUUID().toString(), ton).update();
        }
        kiemTraPhamVi("", "", "" + dior, a, c);
        kiemTraPhamVi("", "" + son, "", a, b);
        kiemTraPhamVi("" + a, "", "", a);
        kiemTraPhamVi("", "" + son, "" + dior, a);
        kiemTraPhamVi("" + a, "" + son, "" + dior, a);
        kiemTraPhamVi("" + a, "", "" + loreal);
        kiemTraPhamVi(a + "," + b, "", "", a, b);
        kiemTraPhamVi("", "", dior + "," + loreal, a, b, c);
        assertThat(phieuGiamGiaService.xemPhamVi("", "", "").sanPham())
            .isEqualTo(jdbc.sql("SELECT COUNT(*) FROM san_pham").query(Long.class).single());
        var pv = phieuGiamGiaService.xemPhamVi("", "" + son, "" + dior);
        assertThat(pv.bienThe()).isEqualTo(2);
        assertThat(pv.khaDung()).isOne();
        var yeuCau = UUID.randomUUID().toString();
        mvc.perform(formChuaXacNhan(BASE + "/new", yeuCau,"FIXED","100").param("danhMuc",""+son).param("thuongHieu",""+dior))
            .andExpect(redirectedUrl(BASE));
        SecurityContextHolder.getContext().setAuthentication(admin);
        var ma = maPhieu(yeuCau);
        var formCu = phieuGiamGiaService.docFormAdmin(ma).form();
        long moi = themSanPham(son, dior);
        kiemTraPhamVi(formCu.getSanPham(), formCu.getDanhMuc(), formCu.getThuongHieu(), a, moi);
        var dong = List.of(dong(a,son,dior), dong(b,son,loreal), dong(c,kem,dior), dong(moi,son,dior));
        assertThat(phieuGiamGiaService.xemGio(maApDung(yeuCau),null,null,dong).phanBo().keySet())
            .containsExactlyInAnyOrder(a,moi);
        jdbc.sql("UPDATE bien_the_san_pham SET so_luong_tam_giu=so_luong_trong_kho WHERE ma_san_pham=?").param(a).update();
        assertThat(phieuGiamGiaService.xemPhamVi(""+a,"","").khaDung()).isZero();
        jdbc.sql("UPDATE bien_the_san_pham SET so_luong_tam_giu=0 WHERE ma_san_pham=?").param(a).update();
        jdbc.sql("UPDATE san_pham SET dang_hoat_dong=false WHERE ma_san_pham=?").param(a).update();
        assertThat(phieuGiamGiaService.xemPhamVi(""+a,"","").canhBao()).contains("chưa có sản phẩm khả dụng");
        long nhanHieuMoi = themNhom("thuong_hieu");
        assertThat(phieuGiamGiaService.xemPhamVi("","",""+nhanHieuMoi).canhBao()).contains("chiến dịch tương lai");
        var tuongLai = formChuaXacNhan(BASE+"/new",UUID.randomUUID().toString(),"FIXED","100")
            .param("thuongHieu",""+nhanHieuMoi);
        mvc.perform(tuongLai).andExpect(model().attributeHasErrors("form"));
        mvc.perform(tuongLai.param("xacNhanPhamVi","true")).andExpect(redirectedUrl(BASE));
        var xungDot = UUID.randomUUID().toString();
        var gui = formChuaXacNhan(BASE+"/new",xungDot,"FIXED","100").param("sanPham",""+a).param("thuongHieu",""+loreal);
        mvc.perform(gui).andExpect(model().attributeHasErrors("form"))
            .andExpect(content().string(containsString("đồng thời thỏa")))
            .andExpect(model().attribute("form", org.hamcrest.Matchers.hasProperty("sanPham", org.hamcrest.Matchers.is(""+a))));
        mvc.perform(gui.param("xacNhanPhamVi","true")).andExpect(redirectedUrl(BASE));
        SecurityContextHolder.getContext().setAuthentication(admin);
        assertThat(phieuGiamGiaService.docFormAdmin(maPhieu(xungDot)).form().getSanPham()).isEqualTo(""+a);
    }

    private com.beautyshop.repository.GioHang_Repository.MucGio dong(long sp, long dm, long th) {
        return new com.beautyshop.repository.GioHang_Repository.MucGio(sp,"","",BigDecimal.valueOf(10000),
            2,1,"",null,null,null,sp,dm,th);
    }

    @Test
    void endpointPhamViChiDocVaKiemTraDauVao() throws Exception {
        String path = BASE + "/scope-preview";
        mvc.perform(post(path).with(csrf()).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous()))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post(path).with(csrf()).with(user("customer").roles("CUSTOMER"))).andExpect(status().isForbidden());
        mvc.perform(post(path)).andExpect(status().isForbidden());
        for (String ids : List.of("abc", "0", "9223372036854775807", "1,".repeat(2001))) {
            mvc.perform(post(path).with(csrf()).param("sanPham", ids)).andExpect(status().isBadRequest());
        }
        var truoc = jdbc.sql("SELECT COUNT(*) FROM phieu_giam_gia").query(Long.class).single();
        mvc.perform(post(path).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.danhSach").isArray());
        assertThat(jdbc.sql("SELECT COUNT(*) FROM phieu_giam_gia").query(Long.class).single()).isEqualTo(truoc);
    }

    @Test
    void luuPhamViQuotaVaAuditChiGhiKhiThayDoi() throws Exception {
        String code = UUID.randomUUID().toString();
        mvc.perform(form(BASE+"/new",code,"FIXED","10000").param("slot","VAN_CHUYEN").param("gioiHanKhach","1"))
            .andExpect(redirectedUrl(BASE));
        long id=maPhieu(code);
        var before=repository.phamVi(id);
        assertThat(before.slot()).isEqualTo("VAN_CHUYEN");
        assertThat(before.gioiHanKhach()).isOne();
        String path=BASE+"/"+id+"/edit";
        var edit = form(path,code,"FIXED","10000").param("slot","VAN_CHUYEN").param("gioiHanKhach","2");
        for (int i=0;i<2;i++) mvc.perform(edit)
            .andExpect(redirectedUrl(BASE));
        assertThat(repository.phamVi(id).gioiHanKhach()).isEqualTo(2);
        assertThat(jdbc.sql("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='VOUCHER_UPDATE' AND ma_doi_tuong=?")
            .param(id).query(Integer.class).single()).isOne();
    }

    @Test
    void chonRongKhongMoRongVaLuuKhongGuiThongBao() throws Exception {
        String code=UUID.randomUUID().toString();
        var before=jdbc.sql("SELECT COUNT(*) FROM chien_dich_thong_bao").query(Long.class).single();
        mvc.perform(form(BASE+"/new",code,"FIXED","10000").param("nhomKhach","SELECTED"))
            .andExpect(model().attributeHasFieldErrors("form","nguoiDung"));
        mvc.perform(form(BASE+"/new",code,"FIXED","10000").param("nhomKhach","ALL"))
            .andExpect(status().is3xxRedirection());
        assertThat(jdbc.sql("SELECT COUNT(*) FROM chien_dich_thong_bao").query(Long.class).single()).isEqualTo(before);
    }

    @Test
    void adminCrudGiuMaVaKhoaQuyenGhi() throws Exception {
        String requestId = UUID.randomUUID().toString();
        mvc.perform(get(BASE).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous()))
            .andExpect(status().is3xxRedirection());
        mvc.perform(get(BASE).with(user("customer").roles("CUSTOMER"))).andExpect(status().isForbidden());
        mvc.perform(post(BASE + "/new").with(user("customer").roles("CUSTOMER")).with(csrf()))
            .andExpect(status().isForbidden());
        mvc.perform(post(BASE + "/new")).andExpect(status().isForbidden());
        mvc.perform(get(BASE + "/new")).andExpect(status().isOk())
            .andExpect(content().string(containsString("name=\"_csrf\"")))
            .andExpect(content().string(containsString("name=\"maYeuCau\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"maApDung\""))));
        mvc.perform(form(BASE + "/new", requestId, "FIXED", "20000")
                .param("maApDung", "MA-TU-NHAP")
                .param("soLuotDaDung", "1").param("soLuotTamGiu", "1"))
            .andExpect(redirectedUrl(BASE));
        long ma = maPhieu(requestId);
        var phieu = repository.timTheoMa(ma, false).orElseThrow();
        var code = phieu.cauHinh().maApDung();
        assertThat(code).matches("GG[0-9]{8}-[0-9]{5,}");
        assertThat(phieu.soLuotDaDung()).isZero();
        assertThat(phieu.soLuotTamGiu()).isZero();
        mvc.perform(get(BASE)).andExpect(status().isOk())
            .andExpect(content().string(containsString(code)))
            .andExpect(content().string(containsString(">0 / 2</strong>")))
            .andExpect(content().string(containsString("Đang giữ 0 · Còn 2")));
        mvc.perform(get(BASE + "/" + ma + "/edit"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("value=\"20000\"")))
            .andExpect(content().string(containsString("value=\"" + code + "\" readonly")));
        mvc.perform(form(BASE + "/" + ma + "/edit", requestId, "PERCENT", "20")
            .param("maApDung", "MA-BI-SUA").with(request -> {
            request.removeParameter("dangHoatDong");
            request.setParameter("_dangHoatDong", "on");
            return request;
        })).andExpect(redirectedUrl(BASE));
        var hienTai = repository.timTheoMa(ma, false).orElseThrow().cauHinh();
        mvc.perform(form(BASE + "/" + ma + "/edit", requestId, "PERCENT", "20").with(request -> {
            request.removeParameter("dangHoatDong");
            request.setParameter("_dangHoatDong", "on");
            request.setParameter("batDauLuc", hienTai.batDauLuc().toString());
            request.setParameter("ketThucLuc", hienTai.ketThucLuc().toString());
            return request;
        })).andExpect(redirectedUrl(BASE));
        assertThat(jdbc.sql("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='VOUCHER_UPDATE' AND ma_doi_tuong=?")
            .param(ma).query(Long.class).single()).isOne();
        var daSua = repository.timTheoMa(ma, false).orElseThrow().cauHinh();
        assertThat(daSua.maApDung()).isEqualTo(code);
        assertThat(daSua.loaiGiamGia()).isEqualTo("PERCENT");
        assertThat(daSua.dangHoatDong()).isFalse();
        assertThatThrownBy(() -> xemTruoc(code, BigDecimal.TEN))
            .isInstanceOf(IllegalArgumentException.class);
        mvc.perform(post(BASE + "/" + ma + "/delete"))
            .andExpect(status().isForbidden());
        mvc.perform(post(BASE + "/" + ma + "/delete").with(csrf()))
            .andExpect(redirectedUrl(BASE)).andExpect(flash().attributeExists("message"));
        mvc.perform(get(BASE + "/" + ma + "/edit")).andExpect(status().isNotFound());
        mvc.perform(form(BASE + "/new", requestId, "FIXED", "20000")).andExpect(redirectedUrl(BASE));
        assertThat(repository.timTheoMa(maPhieu(requestId), false)).isEmpty();
    }

    @Test
    void kiemTraThoiGianDieuKienDonVaTranGiam() throws Exception {
        String requestId = UUID.randomUUID().toString();
        mvc.perform(form(BASE + "/new", requestId, "PERCENT", "101").with(request -> {
            request.setParameter("ketThucLuc", request.getParameter("batDauLuc"));
            return request;
        })).andExpect(model().attributeHasFieldErrors("form", "giaTriGiam", "ketThucLuc"));
        mvc.perform(form(BASE + "/new", requestId, "FIXED", "50.5"))
            .andExpect(model().attributeHasFieldErrors("form", "giaTriGiam"));
        mvc.perform(form(BASE + "/new", requestId, "FIXED", "250000").with(request -> {
            request.setParameter("donToiThieu", "100000");
            return request;
        })).andExpect(redirectedUrl(BASE));
        long ma = maPhieu(requestId);
        String code = repository.timTheoMa(ma, false).orElseThrow().cauHinh().maApDung();
        assertThatThrownBy(() -> xemTruoc(code, new BigDecimal("99999")))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("mức tối thiểu");
        assertThat(xemTruoc(code, new BigDecimal("100000")).soTien())
            .isEqualByComparingTo("100000");
        mvc.perform(form(BASE + "/" + ma + "/edit", requestId, "PERCENT", "10").param("mucGiamToiDa", "20000"))
            .andExpect(redirectedUrl(BASE));
        assertThat(xemTruoc(code, new BigDecimal("100005")).soTien())
            .isEqualByComparingTo("10000");
        assertThat(xemTruoc(code, new BigDecimal("510000")).soTien())
            .isEqualByComparingTo("20000");
        assertThat(repository.timTheoMa(ma, false).orElseThrow().soLuotConLai()).isEqualTo(2);
        var batDau = LocalDateTime.now(ZoneOffset.UTC).minusDays(1).withNano(123456000);
        var ketThuc = batDau.plusDays(2);
        jdbc.sql("UPDATE phieu_giam_gia SET bat_dau_luc = ?, ket_thuc_luc = ? WHERE ma_phieu_giam_gia = ?")
            .params(batDau, ketThuc, ma).update();
        String sua = BASE + "/" + ma + "/edit";
        mvc.perform(get(sua)).andExpect(status().isOk())
            .andExpect(content().string(containsString("value=\"" + batDau.truncatedTo(ChronoUnit.MILLIS) + "\"")));
        mvc.perform(form(sua, requestId, "PERCENT", "10").with(request -> {
            request.setParameter("batDauLuc", batDau.truncatedTo(ChronoUnit.MILLIS).toString());
            request.setParameter("ketThucLuc", ketThuc.truncatedTo(ChronoUnit.MILLIS).toString());
            return request;
        })).andExpect(redirectedUrl(BASE));
        assertThat(repository.timTheoMa(ma, false).orElseThrow().cauHinh().ketThucLuc()).isEqualTo(ketThuc);
        jdbc.sql("""
            UPDATE phieu_giam_gia
            SET bat_dau_luc = UTC_TIMESTAMP() - INTERVAL 2 DAY, ket_thuc_luc = UTC_TIMESTAMP() - INTERVAL 1 DAY
            WHERE ma_phieu_giam_gia = ?
            """).param(ma).update();
        assertThatThrownBy(() -> xemTruoc(code, new BigDecimal("510000")))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("hết hạn");
    }

    @Test
    void capMaTheoNgayVietNamVaRollbackKhongMatSo() throws Exception {
        var truocNuaDem = Instant.parse("2031-12-01T16:59:59Z");
        var nuaDem = truocNuaDem.plusSeconds(1);
        var requestId = UUID.randomUUID().toString();
        guiLuc(truocNuaDem, requestId, true);
        assertThat(jdbc.sql("SELECT EXISTS (SELECT 1 FROM yeu_cau_tao_phieu_giam_gia WHERE ma_yeu_cau=?)")
            .param(requestId).query(Boolean.class).single()).isFalse();
        guiLuc(truocNuaDem, requestId, false);
        assertThat(maApDung(requestId)).isEqualTo("GG01122031-00001");

        var second = UUID.randomUUID().toString();
        guiLuc(truocNuaDem, second, false);
        assertThat(maApDung(second)).isEqualTo("GG01122031-00002");
        mvc.perform(post(BASE + "/" + maPhieu(second) + "/delete").with(csrf())).andExpect(redirectedUrl(BASE));

        var third = UUID.randomUUID().toString();
        guiLuc(truocNuaDem, third, false);
        assertThat(maApDung(third)).isEqualTo("GG01122031-00003");

        var nextDay = UUID.randomUUID().toString();
        guiLuc(nuaDem, nextDay, false);
        assertThat(maApDung(nextDay)).isEqualTo("GG02122031-00001");
        jdbc.sql("UPDATE thu_tu_phieu_giam_gia_ngay SET thu_tu=99999 WHERE ngay='2031-12-02'").update();
        var sixDigits = UUID.randomUUID().toString();
        guiLuc(nuaDem, sixDigits, false);
        assertThat(maApDung(sixDigits)).isEqualTo("GG02122031-100000");
    }

    @Test
    void taoDongThoiVaGuiLaiCungMotForm() throws Exception {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var email = "voucher-" + UUID.randomUUID() + "@example.invalid";
        jdbc.sql("""
            INSERT INTO nguoi_dung (email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,'fixture','Fixture','ADMIN')
            """).param(email).update();
        var adminB = nguoiDungDetails.loadUserByUsername(email);
        var authB = UsernamePasswordAuthenticationToken.authenticated(adminB, null, adminB.getAuthorities());
        var requestA = UUID.randomUUID().toString();
        var requestB = UUID.randomUUID().toString();
        var demVoucher = "SELECT COUNT(*) FROM phieu_giam_gia WHERE loai_giam_gia='FIXED' AND gia_tri_giam=10";
        long truoc = jdbc.sql(demVoucher).query(Long.class).single();
        var start = new CountDownLatch(1);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var pending = List.of(requestA, requestB, requestA).stream().map(requestId -> pool.submit(() -> {
                assertThat(start.await(10, TimeUnit.SECONDS)).isTrue();
                mvc.perform(form(BASE + "/new", requestId, "FIXED", "10")
                    .with(authentication(requestB.equals(requestId) ? authB : auth)))
                    .andExpect(redirectedUrl(BASE));
                return null;
            })).toList();
            start.countDown();
            for (var result : pending) result.get(20, TimeUnit.SECONDS);
        }
        mvc.perform(get(BASE)).andExpect(status().isOk());
        assertThat(maApDung(requestA)).isNotEqualTo(maApDung(requestB));
        assertThat(jdbc.sql("""
            SELECT COUNT(DISTINCT ma_nguoi_thuc_hien) FROM nhat_ky_quan_tri
            WHERE hanh_dong='VOUCHER_CREATE' AND ma_doi_tuong IN (?,?)
            """).params(maPhieu(requestA), maPhieu(requestB)).query(Integer.class).single()).isEqualTo(2);
        assertThat(jdbc.sql(demVoucher).query(Long.class).single()).isEqualTo(truoc + 2);
    }

    @Test
    void maCuCungDinhDangDuocGiuVaBoQuaKhiCapMa() {
        jdbc.sql("""
            INSERT INTO phieu_giam_gia (ma_ap_dung, loai_giam_gia, gia_tri_giam, gioi_han_su_dung, bat_dau_luc, ket_thuc_luc)
            VALUES ('GG03122031-00001', 'FIXED', 10000, 2, UTC_TIMESTAMP() - INTERVAL 1 DAY, UTC_TIMESTAMP() + INTERVAL 1 DAY)
            """).update();
        var requestId = UUID.randomUUID().toString();
        guiLuc(Instant.parse("2031-12-03T01:00:00Z"), requestId, false);
        assertThat(maApDung(requestId)).isEqualTo("GG03122031-00002");
        assertThat(xemTruoc("gg03122031-00001", new BigDecimal("50000")).soTien()).isEqualByComparingTo("10000");
    }

    private void guiLuc(Instant luc, String requestId, boolean rollback) {
        new TransactionTemplate(transactionManager).executeWithoutResult(tx -> {
            jdbc.sql("SET timestamp = ?").param(luc.getEpochSecond()).update();
            try {
                mvc.perform(form(BASE + "/new", requestId, "FIXED", "1000")).andExpect(redirectedUrl(BASE));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            } finally {
                jdbc.sql("SET timestamp = DEFAULT").update();
            }
            if (rollback) tx.setRollbackOnly();
        });
    }

    private MockHttpServletRequestBuilder form(String path, String requestId, String loai, String giaTri) {
        // Các test CRUD tạo voucher cho cả catalog, kể cả khi fixture còn trống.
        return formChuaXacNhan(path, requestId, loai, giaTri).param("xacNhanPhamVi", "true");
    }

    private MockHttpServletRequestBuilder formChuaXacNhan(String path, String requestId, String loai, String giaTri) {
        var now = LocalDateTime.now(ZoneOffset.UTC).withNano(0);
        return post(path).with(csrf())
            .param("maYeuCau", requestId).param("loaiGiamGia", loai).param("giaTriGiam", giaTri)
            .param("donToiThieu", "0").param("gioiHanSuDung", "2").param("dangHoatDong", "true")
            .param("batDauLuc", now.minusDays(1).toString()).param("ketThucLuc", now.plusDays(1).toString());
    }

    private long maPhieu(String requestId) {
        return jdbc.sql("SELECT ma_phieu_giam_gia FROM yeu_cau_tao_phieu_giam_gia WHERE ma_yeu_cau = ?")
            .param(requestId).query(Long.class).single();
    }

    private String maApDung(String requestId) {
        return repository.timTheoMa(maPhieu(requestId), false).orElseThrow().cauHinh().maApDung();
    }
}
