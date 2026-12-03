package com.beautyshop.controller;

import com.beautyshop.repository.NguoiDung_Repository;
import com.beautyshop.security.LoginSuccess_Handler;
import com.beautyshop.security.Security_Config;
import com.beautyshop.service.DonHang_Service;
import com.beautyshop.service.GioHang_Service;
import com.beautyshop.service.SauMua_Service;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DonHang_Controller.class)
@Import(Security_Config.class)
class DonHangPagesTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonHang_Service donHang;
    @MockitoBean SauMua_Service sauMua;
    @MockitoBean GioHang_Service gioHang;
    @MockitoBean com.beautyshop.service.VanChuyen_Service vanChuyen;
    @MockitoBean PhienMuaLai phienMuaLai;
    @MockitoBean LoginSuccess_Handler loginSuccess;
    @MockitoBean NguoiDung_Repository nguoiDung;

    @Test
    void lichSuYeuCauDangNhapVaChiDanhChoCustomer() throws Exception {
        mvc.perform(get("/orders")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get("/orders").with(user("qa-admin").roles("ADMIN"))).andExpect(status().isForbidden());
        verifyNoInteractions(donHang);
    }

    @Test
    void huyThieuCsrfBiTuChoiTruocKhiGoiService() throws Exception {
        mvc.perform(post("/orders/40/cancel").with(user("qa-customer").roles("CUSTOMER")))
            .andExpect(status().isForbidden());
        verifyNoInteractions(donHang);
    }

    @Test
    void donKhongThuocKhachTra404ChoCaDocVaHuy() throws Exception {
        when(donHang.chiTietCustomer(40L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND)).when(donHang).huyCustomer(40L);

        mvc.perform(get("/orders/40").with(user("qa-customer").roles("CUSTOMER"))).andExpect(status().isNotFound());
        mvc.perform(post("/orders/40/cancel").with(user("qa-customer").roles("CUSTOMER")).with(csrf()))
            .andExpect(status().isNotFound());
    }

    @Test
    void huyDonDangDongGoiChuyenVeChiTietKemThongBaoLoi() throws Exception {
        doThrow(new IllegalStateException("Đơn hiện không thể hủy.")).when(donHang).huyCustomer(40L);

        mvc.perform(post("/orders/40/cancel").with(user("qa-customer").roles("CUSTOMER")).with(csrf()))
            .andExpect(status().isFound()).andExpect(redirectedUrl("/orders/40"))
            .andExpect(flash().attribute("error", "Đơn hiện không thể hủy."));
    }
}
