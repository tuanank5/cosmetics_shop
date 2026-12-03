package com.beautyshop.controller.admin;

import com.beautyshop.order.OrderStatus;
import com.beautyshop.repository.NguoiDung_Repository;
import com.beautyshop.security.LoginSuccess_Handler;
import com.beautyshop.security.Security_Config;
import com.beautyshop.service.DonHang_Service;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminDonHang_Controller.class)
@Import(Security_Config.class)
class AdminDonHangPagesTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonHang_Service donHang;
    @MockitoBean com.beautyshop.service.VanChuyen_Service vanChuyen;
    @MockitoBean LoginSuccess_Handler loginSuccess;
    @MockitoBean NguoiDung_Repository nguoiDung;

    @Test
    void xacNhanHopLeChuyenVeChiTietKemThongBaoThanhCong() throws Exception {
        mvc.perform(post("/admin/orders/40/status").with(user("qa-admin").roles("ADMIN")).with(csrf())
                .param("status", "CONFIRMED"))
            .andExpect(status().isFound()).andExpect(redirectedUrl("/admin/orders/40"))
            .andExpect(flash().attribute("message", "Đã cập nhật trạng thái đơn."));
        verify(donHang).chuyenAdmin(40L, OrderStatus.CONFIRMED);
    }

    @Test
    void trangThaiSaiVaCustomerBiChanTruocKhiGoiService() throws Exception {
        mvc.perform(post("/admin/orders/40/status").with(user("qa-admin").roles("ADMIN")).with(csrf())
                .param("status", "UNKNOWN"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/admin/orders/40/status").with(user("qa-customer").roles("CUSTOMER")).with(csrf())
                .param("status", "CONFIRMED"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(donHang);
    }
}
