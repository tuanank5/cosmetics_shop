package com.beautyshop.controller.admin;

import com.beautyshop.dto.BoLocDanhSachAdmin;
import com.beautyshop.repository.NguoiDung_Repository;
import com.beautyshop.repository.PhieuGiamGia_Repository.CauHinh;
import com.beautyshop.repository.PhieuGiamGia_Repository.ThongTin;
import com.beautyshop.security.LoginSuccess_Handler;
import com.beautyshop.security.Security_Config;
import com.beautyshop.service.PhieuGiamGia_Service;
import java.math.BigDecimal;
import com.beautyshop.config.GioVietNam;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminPhieuGiamGia_Controller.class)
@Import(Security_Config.class)
class AdminPhieuGiamGiaPagesTest {
    private static final String DANH_SACH = "/admin/vouchers";
    private static final String XOA = DANH_SACH + "/41/delete";

    @Autowired MockMvc mvc;
    @MockitoBean LoginSuccess_Handler loginSuccess;
    @MockitoBean NguoiDung_Repository nguoiDungRepository;
    @MockitoBean PhieuGiamGia_Service phieuGiamGiaService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void bangHienThiMaGiaTriHieuLucVaGiuBoLoc() throws Exception {
        var loc = new BoLocDanhSachAdmin("GG", true, null, null);
        var trang = PageRequest.of(1, 15);
        var gioVietNam = GioVietNam.bayGio();
        List<ThongTin> phieu = List.of(
            new ThongTin(41, cauHinh("GG01122026-00001", "PERCENT", 15, new BigDecimal("50000"),
                gioVietNam.minusDays(2), gioVietNam.plusDays(2), true), 0, 0, "HANG", 2),
            new ThongTin(42, cauHinh("GG01122026-00002", "FIXED", 25000, null,
                gioVietNam.plusDays(1), gioVietNam.plusDays(3), true), 3, 1, "VAN_CHUYEN", null),
            new ThongTin(43, cauHinh("GG01122026-00003", "FIXED", 25000, null,
                gioVietNam.minusDays(3), gioVietNam.minusDays(1), true), 0, 0, "HANG", null));
        when(phieuGiamGiaService.danhSachAdmin(loc, trang)).thenReturn(new PageImpl<>(phieu, trang, 18));

        mvc.perform(get(DANH_SACH).param("q", "GG").param("active", "true").param("page", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/voucher/list"))
            .andExpect(content().string(containsString("class=\"admin-table admin-voucher-list__table\"")))
            .andExpect(content().string(containsString("GG01122026-00001")))
            .andExpect(content().string(containsString("Vận chuyển")))
            .andExpect(content().string(containsString(">15%</strong>")))
            .andExpect(content().string(containsString(">25.000 ₫</strong>")))
            .andExpect(content().string(containsString("Tối đa 50.000 ₫")))
            .andExpect(content().string(containsString(">100.000 ₫</td>")))
            .andExpect(content().string(containsString("Hiệu lực")))
            .andExpect(content().string(containsString("datetime=\"" + gioVietNam.minusDays(2) + "+07:00\"")))
            .andExpect(content().string(containsString(">3 / 10</strong>")))
            .andExpect(content().string(containsString("Đang giữ 1 · Còn 6")))
            .andExpect(content().string(containsString("Tối đa 2 lượt/khách")))
            .andExpect(content().string(containsString(">Đang hiệu lực</span>")))
            .andExpect(content().string(containsString(">Chưa bắt đầu</span>")))
            .andExpect(content().string(containsString(">Đã hết hạn</span>")))
            .andExpect(content().string(containsString("/admin/vouchers?q=GG&amp;active=true&amp;page=0")))
            .andExpect(content().string(containsString("/admin/vouchers/41/edit?listQ=GG&amp;listActive=true&amp;listPage=1")))
            .andExpect(content().string(containsString("/admin/vouchers/new?listQ=GG&amp;listActive=true&amp;listPage=1")))
            .andExpect(content().string(containsString("/admin/notifications?voucher=41")))
            .andExpect(content().string(containsString("action=\"" + XOA + "\"")))
            .andExpect(content().string(not(containsString("action=\"/admin/vouchers/42/delete\""))))
            .andExpect(content().string(containsString("data-confirm=\"Xóa vĩnh viễn mã GG01122026-00001?")))
            .andExpect(content().string(containsString("name=\"_csrf\"")))
            .andExpect(content().string(containsString("name=\"listPage\" value=\"1\"")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void phieuTatVaDanhSachTrong() throws Exception {
        var gioVietNam = GioVietNam.bayGio();
        var phieu = new ThongTin(41, cauHinh("MA-CU", "FIXED", 10000, null,
            gioVietNam.minusDays(2), gioVietNam.plusDays(2), false), 0, 0, "HANG", null);
        when(phieuGiamGiaService.danhSachAdmin(any(), any()))
            .thenReturn(new PageImpl<>(List.of(phieu)), Page.empty());

        mvc.perform(get(DANH_SACH)).andExpect(status().isOk())
            .andExpect(content().string(containsString(">MA-CU</th>")))
            .andExpect(content().string(containsString(">Đã tắt</span>")));
        mvc.perform(get(DANH_SACH).param("q", "khong-co")).andExpect(status().isOk())
            .andExpect(content().string(containsString("Không tìm thấy mã giảm giá phù hợp.")))
            .andExpect(content().string(not(containsString("admin-voucher-list__table"))));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void xoaCanCsrfVaQuayLaiBoLoc() throws Exception {
        mvc.perform(post(XOA)).andExpect(status().isForbidden());
        verifyNoInteractions(phieuGiamGiaService);

        mvc.perform(post(XOA).with(csrf()).param("listQ", "GG").param("listActive", "true").param("listPage", "1"))
            .andExpect(redirectedUrl(DANH_SACH + "?q=GG&active=true&page=1#admin-row-41"));
        verify(phieuGiamGiaService).xoaAdmin(41);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerKhongDuocXemHoacXoaVoucherAdmin() throws Exception {
        mvc.perform(get(DANH_SACH)).andExpect(status().isForbidden());
        mvc.perform(post(XOA).with(csrf())).andExpect(status().isForbidden());
        verifyNoInteractions(phieuGiamGiaService);
    }

    private CauHinh cauHinh(String ma, String loai, long giaTri, BigDecimal toiDa, LocalDateTime batDau,
                           LocalDateTime ketThuc, boolean bat) {
        return new CauHinh(ma, loai, BigDecimal.valueOf(giaTri), toiDa, BigDecimal.valueOf(100000), 10, batDau, ketThuc, bat);
    }
}
