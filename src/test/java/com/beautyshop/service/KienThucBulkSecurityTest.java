package com.beautyshop.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(KienThucBulkSecurityTest.Config.class)
class KienThucBulkSecurityTest {
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean JdbcClient jdbc() { return mock(JdbcClient.class); }
        @Bean SuKienQuanTri_Service audit() { return mock(SuKienQuanTri_Service.class); }
        @Bean KienThucSanPham_Service service(JdbcClient jdbc,SuKienQuanTri_Service audit) {
            return new KienThucSanPham_Service(jdbc,audit);
        }
    }
    @Autowired KienThucSanPham_Service service;
    @Autowired JdbcClient jdbc;
    @Test @WithMockUser(roles="CUSTOMER") void customerCannotBypassController() {
        assertThatThrownBy(()->service.reviewBatch(java.util.List.of(),true)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(()->service.prepareReview(java.util.List.of(),false)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(()->service.knowledge("","","DRAFT","",0)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(jdbc);
    }
}
