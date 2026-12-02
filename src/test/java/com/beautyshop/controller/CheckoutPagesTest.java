package com.beautyshop.controller;

import com.beautyshop.dto.DiaChiHienThi;
import com.beautyshop.model.NguoiDung;
import com.beautyshop.repository.GioHang_Repository.MucGio;
import com.beautyshop.repository.NguoiDung_Repository;
import com.beautyshop.security.*;
import com.beautyshop.service.*;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(Checkout_Controller.class)
@Import(Security_Config.class)
class CheckoutPagesTest {
    @Autowired MockMvc mvc;
    @MockitoBean DonHang_Service orders;
    @MockitoBean GioHang_Service cart;
    @MockitoBean DiaChiNguoiDung_Service addresses;
    @MockitoBean PhieuGiamGia_Service vouchers;
    @MockitoBean Momo_Facade momo;
    @MockitoBean LoginSuccess_Handler login;
    @MockitoBean NguoiDung_Repository users;
    @MockitoBean org.springframework.security.core.userdetails.UserDetailsService userDetails;
    PhienNguoiDung customer;

    @BeforeEach
    void setup() {
        var account = spy(new NguoiDung("fixture@example.invalid", "not-used-for-login", "Khách fixture"));
        doReturn(7L).when(account).getMaNguoiDung();
        when(users.findByEmail(account.getEmail())).thenReturn(Optional.of(account));
        var state = mock(NguoiDung_Repository.TrangThaiPhien.class);
        when(state.isKichHoat()).thenReturn(true);
        when(state.getVaiTro()).thenReturn(NguoiDung.VaiTro.CUSTOMER);
        when(users.findTrangThai(7L)).thenReturn(Optional.of(state));
        customer = (PhienNguoiDung) new NguoiDungDetails_Service(users).loadUserByUsername(account.getEmail());
        var address = new DiaChiHienThi(1L, "Khách fixture", "000", "Địa chỉ fixture", true);
        when(addresses.danhSach(7L)).thenReturn(List.of(address));
        when(cart.docGioCustomer(7L)).thenReturn(List.of(new MucGio(22,"Kem dưỡng","4 oz",new BigDecimal("245000"),10,2,"QA-22",null,null,null)));
        when(vouchers.xemGio(any(),any(),eq(7L),anyList())).thenReturn(baoGia(50L,new BigDecimal("50000")));
        when(vouchers.xemGio(isNull(),any(),eq(7L),anyList())).thenReturn(baoGia(null, BigDecimal.ZERO));
        when(vouchers.goiYCheckout(eq(7L),anyList())).thenReturn(
            new PhieuGiamGia_Service.GoiY("", "", baoGia(null, BigDecimal.ZERO), List.of(), false));
    }

    private PhieuGiamGia_Service.BaoGia baoGia(Long id, BigDecimal giam) {
        var phi = new BigDecimal("25000");
        return new PhieuGiamGia_Service.BaoGia(new PhieuGiamGia_Service.GiamGia(id,giam),
            new PhieuGiamGia_Service.GiamGia(null,BigDecimal.ZERO), phi, new BigDecimal("515000").subtract(giam), java.util.Map.of());
    }

    String quote(String voucher) throws Exception {
        return mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf()).param("addressId","1").param("voucher",voucher))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test void baoGiaDemSoLuongTuCungDanhSachGio() throws Exception {
        mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf()).param("addressId","1"))
            .andExpect(status().isOk()).andExpect(model().attribute("uiCartCount", 2L));
        verify(cart).docGioCustomer(7L);
    }

    void unconfirmed(String html) {
        assertThat(html).contains("Chưa xác nhận", "data-quote-valid=\"false\"")
            .doesNotContain("data-checkout-discount", "data-checkout-shipping", "data-checkout-total");
    }

    @Test void accessFollowsExistingRolesAndCsrf() throws Exception {
        mvc.perform(get("/checkout")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get("/checkout").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        for (String path : List.of("/checkout/quote","/checkout")) {
            mvc.perform(post(path).with(user(customer)).param("addressId","1")).andExpect(status().isForbidden());
            mvc.perform(post(path).with(user("admin").roles("ADMIN")).with(csrf()).param("addressId","1")).andExpect(status().isForbidden());
        }
        verifyNoInteractions(orders,vouchers);
    }

    @Test void getQuotesTheDefaultAddressWithoutRequiringInteraction() throws Exception {
        var result=mvc.perform(get("/checkout").with(user(customer))).andExpect(status().isOk())
            .andExpect(model().attribute("baoGiaHopLe",true)).andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("490.000 ₫", "515.000 ₫",
                "name=\"_csrf\"", "action=\"/checkout/quote\"", "data-quote-fallback", "Giao đến Khách fixture")
            .doesNotContain("Tính lại tổng tiền", "gsap-", "home-motion.js", "value=\"MOMO\"");
        verify(vouchers).goiYCheckout(eq(7L),anyList());
        verifyNoInteractions(orders);
    }

    @Test void autoBindsResolvedCodesAndManualAndNoneDoNotSwitchToAuto() throws Exception {
        when(vouchers.goiYCheckout(eq(7L), anyList())).thenReturn(new PhieuGiamGia_Service.GoiY(
            "AUTO-HANG", "AUTO-SHIP", baoGia(50L, new BigDecimal("50000")), List.of(), false));
        var auto = mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf())
                .param("addressId", "1").param("voucherMode", "AUTO").param("voucher", "IGNORE"))
            .andExpect(status().isOk()).andExpect(model().attribute("voucherDaTinh", "AUTO-HANG"))
            .andExpect(model().attribute("shipDaTinh", "AUTO-SHIP")).andReturn();
        var signed = (com.beautyshop.service.BaoGiaXacNhan) auto.getRequest().getSession().getAttribute("baoGiaCheckout");
        assertThat(signed.voucher()).isEqualTo("AUTO-HANG");
        assertThat(signed.ship()).isEqualTo("AUTO-SHIP");
        assertThat(auto.getResponse().getContentAsString())
            .doesNotContain("name=\"ship\"", "checkout-voucher-ship", "CLIENT-SHIP");
        when(orders.datTheoBaoGia(7L, 1L, "AUTO-HANG", "AUTO-SHIP", "COD", signed)).thenReturn(903L);
        mvc.perform(post("/checkout").with(user(customer)).with(csrf())
                .session((org.springframework.mock.web.MockHttpSession) auto.getRequest().getSession())
                .param("addressId","1").param("voucherMode","AUTO").param("voucher","AUTO-HANG")
                .param("ship","CLIENT-SHIP").param("maBaoGia",signed.ma().toString()))
            .andExpect(redirectedUrl("/orders/903"));
        mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf())
                .param("addressId", "1").param("voucherMode", "MANUAL").param("voucher", "PRIVATE").param("ship", "CLIENT-SHIP"))
            .andExpect(status().isOk()).andExpect(model().attribute("voucherDaTinh", "PRIVATE"));
        mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf())
                .param("addressId", "1").param("voucherMode", "NONE").param("voucher", "IGNORE"))
            .andExpect(status().isOk()).andExpect(model().attribute("voucherDaTinh", ""));
        verify(vouchers).xemGio(eq("PRIVATE"), isNull(), eq(7L), anyList());
        verify(vouchers).xemGio(eq(""), eq(""), eq(7L), anyList());
    }

    @Test void successfulQuoteUsesOnlyServerAmountsAndRetainsContract() throws Exception {
        String html=quote("SAVE50");
        assertThat(html).contains("data-quote-valid=\"true\"", "50.000 ₫", "25.000 ₫", "465.000 ₫",
                "Mã giảm giá hợp lệ: SAVE50", "Giao đến Khách fixture · Địa chỉ fixture")
            .contains("type=\"hidden\" name=\"addressId\" value=\"1\"", "type=\"hidden\" name=\"voucher\" value=\"SAVE50\"",
                "action=\"/checkout\"");
        verify(vouchers).xemGio(eq("SAVE50"),isNull(),eq(7L),anyList());
        verifyNoInteractions(orders);
    }

    @ParameterizedTest @ValueSource(strings={"", "ZERO"})
    void confirmedZeroDiscountIsNotAnErrorOrAnInventedPromotion(String voucher) throws Exception {
        when(vouchers.xemGio(any(),any(),eq(7L),anyList())).thenReturn(baoGia(voucher.isEmpty()?null:1L,BigDecimal.ZERO));
        assertThat(quote(voucher)).contains("data-quote-valid=\"true\"", "0 ₫", "515.000 ₫")
            .doesNotContain("đã áp dụng", "role=\"alert\"");
    }

    @ParameterizedTest @ValueSource(strings={"INVALID","EXPIRED","EXHAUSTED","MINIMUM"})
    void voucherErrorsKeepTheCodeWithoutClaimingAConfirmedTotal(String code) throws Exception {
        when(vouchers.xemGio(eq(code),any(),eq(7L),anyList())).thenThrow(new IllegalArgumentException("Voucher không hợp lệ hoặc chưa đủ điều kiện."));
        String html=quote(code);unconfirmed(html);
        assertThat(html).contains("value=\""+code+"\"", "aria-invalid=\"true\"", "voucher-error", "role=\"alert\"");
        verifyNoInteractions(orders);
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder datDon(String voucher) throws Exception {
        var result = mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf())
            .param("addressId", "1").param("voucher", voucher)).andExpect(status().isOk()).andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) result.getRequest().getSession();
        var gia = (BaoGiaXacNhan) session.getAttribute("baoGiaCheckout");
        return post("/checkout").session(session).with(user(customer)).with(csrf())
            .param("addressId", "1").param("voucher", voucher).param("maBaoGia", gia.ma().toString());
    }

    @ParameterizedTest @ValueSource(strings={"conflict","state"})
    void quoteFailuresRequireARefresh(String type) throws Exception {
        when(vouchers.xemGio(any(),any(),eq(7L),anyList())).thenThrow(type.equals("conflict")?new ConcurrencyFailureException("fixture"):new IllegalStateException("fixture"));
        String html=quote("SAVE50");unconfirmed(html);assertThat(html).contains("Chưa thể tính tổng tiền");
    }

    @ParameterizedTest @ValueSource(strings={"", "0", "999", "abc"})
    void invalidAddressCannotProduceConfirmedQuote(String id) throws Exception {
        String html=mvc.perform(post("/checkout/quote").with(user(customer)).with(csrf()).param("addressId",id).param("voucher","SAVE50"))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form","addressId"))
            .andReturn().getResponse().getContentAsString();
        unconfirmed(html);assertThat(html).contains("Chọn địa chỉ giao hàng hợp lệ của bạn.").doesNotContain("Failed to convert");
        verifyNoInteractions(vouchers,orders);
    }

    @Test void emptyCartAndMissingAddressesDisableOrdering() throws Exception {
        when(cart.docGioCustomer(7L)).thenReturn(List.of());
        String empty=quote("SAVE50");assertThat(empty).contains("Giỏ hàng đang trống", "data-place-order disabled");
        when(addresses.danhSach(7L)).thenReturn(List.of());
        String missing=mvc.perform(get("/checkout").with(user(customer))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(missing).contains("Thêm địa chỉ giao hàng", "/account/addresses/new", "data-place-order disabled");
        verifyNoInteractions(vouchers,orders);
    }

    @Test void quoteRejectsCartWhenASecondSkuIsNoLongerAvailable() throws Exception {
        var first = cart.docGioCustomer(7L).getFirst();
        var unavailable = new MucGio(23, "Tinh chất", "50 ml", new BigDecimal("90000"), 0, 1, "QA-23", null, null, null);
        when(cart.docGioCustomer(7L)).thenReturn(List.of(first, unavailable));
        String html = quote("SAVE50");
        unconfirmed(html);
        assertThat(html).contains("QA-23", "Sửa giỏ hàng", "value=\"SAVE50\"");
        verifyNoInteractions(vouchers, orders);
    }

    @ParameterizedTest @ValueSource(strings={"conflict","stock","voucher"})
    void failedSubmitAfterValidQuoteKeepsCodeAndInvalidatesAllDerivedAmounts(String type) throws Exception {
        assertThat(quote("SAVE50")).contains("465.000 ₫");
        RuntimeException failure=switch(type){case "conflict"->new ConcurrencyFailureException("fixture");case "stock"->new IllegalStateException("Không đủ tồn.");default->new IllegalArgumentException("Voucher hết lượt.");};
        when(orders.datTheoBaoGia(eq(7L),eq(1L),eq("SAVE50"),isNull(),eq("COD"),any())).thenThrow(failure);
        String html=mvc.perform(datDon("SAVE50"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        if (type.equals("conflict")) unconfirmed(html);
        else assertThat(html).contains("Xác nhận giá mới");
        assertThat(html).contains("value=\"SAVE50\"", "role=\"alert\"").doesNotContain("515.000 ₫");
        assertThat(quote("SAVE50")).contains("465.000 ₫");
    }

    @Test void codStillSubmitsDirectlyAndIgnoresClientPriceOrQuoteFlags() throws Exception {
        when(orders.datTheoBaoGia(eq(7L),eq(1L),eq("SAVE50"),isNull(),eq("COD"),any())).thenReturn(901L);
        mvc.perform(datDon("SAVE50")
                .param("price","1").param("tong","1").param("baoGiaHopLe","true"))
            .andExpect(redirectedUrl("/orders/901")).andExpect(flash().attribute("message","Đã đặt đơn COD."));
        verify(orders).datTheoBaoGia(eq(7L),eq(1L),eq("SAVE50"),isNull(),eq("COD"),any());
    }

    @ParameterizedTest @ValueSource(strings={"abc", "0", ""})
    void invalidSubmitDoesNotCallOrderService(String address) throws Exception {
        mvc.perform(post("/checkout").with(user(customer)).with(csrf()).param("addressId",address))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form","addressId"))
            .andExpect(model().attribute("baoGiaHopLe",false));
        verifyNoInteractions(orders);
    }

    @Test void oversizedVoucherAndUnknownPaymentCannotReportSuccess() throws Exception {
        mvc.perform(post("/checkout").with(user(customer)).with(csrf()).param("addressId","1").param("voucher","a".repeat(81)))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form","voucher"));
        mvc.perform(post("/checkout").with(user(customer)).with(csrf()).param("addressId","1").param("payment","OTHER"))
            .andExpect(status().isOk()).andExpect(model().attributeHasErrors("form"));
        verifyNoInteractions(orders);
    }

    @Test void momoOffDirectSubmitReliesOnExistingServiceGuard() throws Exception {
        when(orders.datTheoBaoGia(eq(7L),eq(1L),eq(""),isNull(),eq("MOMO"),any())).thenThrow(new IllegalStateException("MoMo chưa khả dụng."));
        String html=mvc.perform(datDon("").param("payment","MOMO"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(html).contains("MoMo chưa khả dụng.").doesNotContain("value=\"MOMO\"");verify(momo,never()).batDau(anyLong());
    }

    @ParameterizedTest @ValueSource(booleans={true,false})
    void momoOnRendersCorrectLabelAndPreservesSubmitter(boolean mockMode) throws Exception {
        when(momo.enabled()).thenReturn(true);when(momo.mock()).thenReturn(mockMode);
        assertThat(quote("SAVE50")).contains("name=\"payment\" value=\"MOMO\"",mockMode?"MÔ PHỎNG - KHÔNG THU TIỀN":"MoMo (chế độ thử nghiệm)");
        when(orders.datTheoBaoGia(eq(7L),eq(1L),eq("SAVE50"),isNull(),eq("MOMO"),any())).thenReturn(902L);
        when(momo.batDau(902L)).thenReturn(Optional.of(URI.create(mockMode?"/payment/momo/mock/902":"https://sandbox.example.invalid/fixture")));
        mvc.perform(datDon("SAVE50").param("payment","MOMO"))
            .andExpect(redirectedUrl(mockMode?"/payment/momo/mock/902":"https://sandbox.example.invalid/fixture"));
        verify(orders).datTheoBaoGia(eq(7L),eq(1L),eq("SAVE50"),isNull(),eq("MOMO"),any());verify(orders,never()).datCOD(anyLong(),anyLong(),any());
    }

    @ParameterizedTest @ValueSource(booleans={true,false})
    void momoCommittedButGatewayUnclearReturnsPendingOrder(boolean throwsError) throws Exception {
        when(orders.datTheoBaoGia(eq(7L),eq(1L),eq("SAVE50"),isNull(),eq("MOMO"),any())).thenReturn(902L);
        if(throwsError)when(momo.batDau(902L)).thenThrow(new IllegalStateException("fixture gateway"));
        else when(momo.batDau(902L)).thenReturn(Optional.empty());
        mvc.perform(datDon("SAVE50").param("payment","MOMO"))
            .andExpect(redirectedUrl("/orders/902")).andExpect(flash().attributeExists("error")).andExpect(flash().attributeCount(1));
    }
}
