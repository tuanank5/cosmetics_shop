package com.beautyshop.controller.admin;

import com.beautyshop.model.NguoiDung.VaiTro;
import com.beautyshop.repository.DanhTinhOAuth_Repository;
import com.beautyshop.repository.NguoiDung_Repository;
import com.beautyshop.repository.NguoiDung_Repository.BaoMatAdmin;
import com.beautyshop.security.LoginSuccess_Handler;
import com.beautyshop.security.Security_Config;
import com.beautyshop.service.LyDoTaiKhoan;
import com.beautyshop.service.MatKhau_Service;
import com.beautyshop.service.ThuTrangThaiTaiKhoan;
import com.beautyshop.service.ThuTrangThaiTaiKhoan.TomTat;
import com.beautyshop.service.ThuTrangThaiTaiKhoan.TrangThai;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminBaoMatTaiKhoan_Controller.class)
@Import(Security_Config.class)
class AdminBaoMatTaiKhoanPagesTest {
    private static final String DETAIL = "/admin/users/42";
    private static final String RESET = DETAIL + "/password-reset";

    @Autowired MockMvc mvc;
    @MockitoBean LoginSuccess_Handler loginSuccess;
    @MockitoBean NguoiDung_Repository users;
    @MockitoBean DanhTinhOAuth_Repository identities;
    @MockitoBean MatKhau_Service passwords;
    @MockitoBean ThuTrangThaiTaiKhoan thu;

    @Test
    @WithMockUser(roles = "ADMIN")
    void hienThiDuLieuTaiKhoanVaGiuBoLocDanhSach() throws Exception {
        var user = taiKhoan(VaiTro.CUSTOMER, true);
        when(user.getMaHienThi()).thenReturn("KH2026120100001");
        when(user.getHoTen()).thenReturn("Khách kiểm thử");
        when(user.getEmail()).thenReturn("customer@example.invalid");
        when(user.getCoMatKhau()).thenReturn(true);
        when(user.getDaXacMinhEmail()).thenReturn(true);
        when(identities.docNhaCungCap(42)).thenReturn(List.of("google"));
        String correlation = "fc5b1070-1b17-49e3-8b7e-31832e9eedbf";
        when(thu.lichSu(42)).thenReturn(List.of(new TomTat(42, 17, LocalDateTime.of(2026, 12, 1, 9, 30),
            LyDoTaiKhoan.DA_XU_LY_RUI_RO, TrangThai.SENT, correlation, 2)));

        mvc.perform(get(DETAIL).param("q", "Fixture").param("active", "false").param("role", "ADMIN")
                .param("page", "2").param("fromList", "true"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Khách kiểm thử</h1>")))
            .andExpect(content().string(containsString("KH2026120100001")))
            .andExpect(content().string(containsString("data-status=\"ACTIVE\">Đang hoạt động")))
            .andExpect(content().string(containsString("<td>Khách hàng</td>")))
            .andExpect(content().string(containsString("<td>Đã liên kết</td>")))
            .andExpect(content().string(containsString("<td>Chưa liên kết</td>")))
            .andExpect(content().string(containsString("<td>01/12/2026 16:30:00</td>")))
            .andExpect(content().string(containsString("<td>Admin #17</td>")))
            .andExpect(content().string(containsString("Đã xử lý lý do bảo mật")))
            .andExpect(content().string(containsString("<td>Máy chủ thư đã tiếp nhận</td>")))
            .andExpect(content().string(containsString("<td class=\"num\">2</td>")))
            .andExpect(content().string(containsString("<code class=\"admin-code\">" + correlation + "</code>")))
            .andExpect(content().string(containsString("class=\"page-breadcrumb\"")))
            .andExpect(content().string(containsString("href=\"/admin/users?q=Fixture&amp;active=false&amp;role=ADMIN&amp;page=2#admin-row-42\">Quản lý tài khoản</a>")))
            .andExpect(content().string(containsString("aria-current=\"page\">Chi tiết tài khoản</li>")))
            .andExpect(content().string(containsString("action=\"" + RESET + "\"")))
            .andExpect(content().string(containsString("name=\"_csrf\"")))
            .andExpect(content().string(containsString("name=\"q\" value=\"Fixture\"")))
            .andExpect(content().string(containsString("name=\"active\" value=\"false\"")))
            .andExpect(content().string(containsString("name=\"role\" value=\"ADMIN\"")))
            .andExpect(content().string(containsString("name=\"page\" value=\"2\"")))
            .andExpect(content().string(containsString("name=\"fromList\" value=\"true\"")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void taiKhoanKhoaVaDuLieuThieuVanHienThi() throws Exception {
        taiKhoan(VaiTro.CUSTOMER, false);
        when(identities.docNhaCungCap(42)).thenReturn(List.of());
        when(thu.lichSu(42)).thenReturn(List.of(new TomTat(42, 0, null, null, null, null, 0)));

        mvc.perform(get(DETAIL))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<h1>Chưa có thông tin</h1>")))
            .andExpect(content().string(containsString("data-status=\"LOCKED\">Đã khóa")))
            .andExpect(content().string(containsString("<td>Chưa có thông tin</td>")))
            .andExpect(content().string(containsString("<td class=\"num\">0</td>")))
            .andExpect(content().string(not(containsString("action=\"" + RESET + "\""))));

        mvc.perform(post(RESET).param("reason", "KHACH_YEU_CAU")).andExpect(status().isForbidden());
        verifyNoInteractions(passwords);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerKhongCoQuyenXemHoacYeuCauDatLai() throws Exception {
        mvc.perform(get(DETAIL)).andExpect(status().isForbidden());
        mvc.perform(post(RESET).with(csrf()).param("reason", "KHACH_YEU_CAU")).andExpect(status().isForbidden());
        verifyNoInteractions(users, identities, thu, passwords);
    }

    private BaoMatAdmin taiKhoan(VaiTro vaiTro, boolean kichHoat) {
        var user = mock(BaoMatAdmin.class);
        when(users.docBaoMatAdmin(42)).thenReturn(Optional.of(user));
        when(user.getVaiTro()).thenReturn(vaiTro);
        when(user.isKichHoat()).thenReturn(kichHoat);
        return user;
    }
}
