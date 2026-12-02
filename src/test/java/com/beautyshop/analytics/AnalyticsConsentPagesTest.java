package com.beautyshop.analytics;

import com.beautyshop.repository.NguoiDung_Repository;
import com.beautyshop.security.LoginSuccess_Handler;
import com.beautyshop.security.Security_Config;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.CannotCreateTransactionException;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(Analytics_Controller.class)
@Import(Security_Config.class)
class AnalyticsConsentPagesTest {
    @Autowired MockMvc mvc;
    @MockitoBean Analytics_Service analytics;
    @MockitoBean NguoiDung_Repository users;
    @MockitoBean UserDetailsService details;
    @MockitoBean LoginSuccess_Handler login;

    @Test void initialAndKnownChoicesAreDistinct() throws Exception {
        mvc.perform(get("/analytics/privacy")).andExpect(status().isOk())
            .andExpect(model().attribute("analyticsChoice","unknown"))
            .andExpect(content().string(not(containsString("class=\"analytics-change\""))))
            .andExpect(content().string(containsString("Về cửa hàng")));
        UUID id=UUID.randomUUID();
        when(analytics.conDongY(id)).thenReturn(true);
        mvc.perform(get("/analytics/privacy").cookie(new Cookie(Analytics_Adapter.COOKIE,id.toString())))
            .andExpect(model().attribute("analyticsChoice","on"))
            .andExpect(content().string(containsString("<details class=\"analytics-change\">")))
            .andExpect(content().string(containsString("Thay đổi lựa chọn")))
            .andExpect(content().string(not(containsString("<details open"))));
        mvc.perform(get("/analytics/privacy").cookie(new Cookie(Analytics_Adapter.COOKIE,"off")))
            .andExpect(model().attribute("analyticsChoice","off"));
        when(analytics.conDongY(id)).thenReturn(false);
        mvc.perform(get("/analytics/privacy").cookie(new Cookie(Analytics_Adapter.COOKIE,id.toString())))
            .andExpect(model().attribute("analyticsChoice","unknown"))
            .andExpect(content().string(not(containsString("data-analytics-widgets"))));
    }

    @Test void saveReturnsToValidatedOriginAndKeepsCookieSecurity() throws Exception {
        when(analytics.taoDongY()).thenReturn(UUID.randomUUID());
        mvc.perform(post("/analytics/consent").secure(true).with(csrf()).param("choice","on").param("returnTo","/products"))
            .andExpect(redirectedUrl("/products")).andExpect(flash().attributeExists("analyticsMessage"))
            .andExpect(header().string("Set-Cookie",allOf(containsString("HttpOnly"),containsString("SameSite=Lax"),containsString("Secure"),containsString("Max-Age=2592000"))));
        mvc.perform(post("/analytics/consent").with(csrf()).with(user("buyer").roles("CUSTOMER")).param("choice","off"))
            .andExpect(redirectedUrl("/analytics/privacy#analytics"));
        mvc.perform(post("/analytics/consent").with(csrf()).with(user("admin").roles("ADMIN")).param("choice","off"))
            .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings={"https://evil.example","//evil.example","/\\evil.example","/%2fevil.example","/products?next=https://evil.example","/analytics/privacy","/login?next=/analytics/privacy","/admin/orders","/products\r\nLocation: https://evil.example","/products#bad","/shop/unknown","/orders/../analytics/privacy"})
    void unsafeReturnTargetsNeverRedirect(String target) throws Exception {
        mvc.perform(post("/analytics/consent").with(csrf()).param("choice","off").param("returnTo",target))
            .andExpect(redirectedUrl("/analytics/privacy#analytics"));
    }

    @Test void storageFailureDoesNotPublishCookieOrSuccessAndRetainsRetry() throws Exception {
        for(RuntimeException failure:java.util.List.of(new DataAccessResourceFailureException("fixture"),new CannotCreateTransactionException("fixture"))) {
            doThrow(failure).when(analytics).taoDongY();
            mvc.perform(post("/analytics/consent").with(csrf()).param("choice","on").param("returnTo","/cart"))
                .andExpect(redirectedUrl("/analytics/privacy?returnTo=%2Fcart#analytics"))
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andExpect(flash().attributeExists("analyticsError"))
                .andExpect(flash().attributeCount(1));
        }
        mvc.perform(get("/analytics/privacy").flashAttr("analyticsError","Chưa thể lưu lựa chọn."))
            .andExpect(content().string(containsString("role=\"alert\"")))
            .andExpect(content().string(containsString("value=\"on\"")))
            .andExpect(content().string(not(containsString("class=\"analytics-change\""))));
    }

    @Test void csrfAndInvalidChoiceCannotWrite() throws Exception {
        mvc.perform(post("/analytics/consent").param("choice","on")).andExpect(status().isForbidden());
        mvc.perform(post("/analytics/consent").with(csrf().useInvalidToken()).param("choice","off")).andExpect(status().isForbidden());
        mvc.perform(post("/analytics/consent").with(csrf()).param("choice","close")).andExpect(status().isBadRequest());
        verify(analytics,never()).taoDongY();
    }
}
