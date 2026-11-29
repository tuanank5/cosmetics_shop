package com.beautyshop.service;

import com.beautyshop.repository.LichSuTuVan_Store;
import com.beautyshop.security.PhienNguoiDung;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class LichSuTuVanTest {
    private final PhienNguoiDung customer=mock(PhienNguoiDung.class);
    private final LichSuTuVan_Store store=mock(LichSuTuVan_Store.class);
    private final LichSuTuVan_Service service;
    private final UUID key=UUID.randomUUID();

    LichSuTuVanTest() {
        when(store.activationAllowed(true)).thenReturn(true);
        service=new LichSuTuVan_Service(store,true);
        clearInvocations(store);
        when(customer.isEnabled()).thenReturn(true);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))).when(customer).getAuthorities();
    }
    @Test void defaultsDisableSavingAndCleanupWithoutMongoOrSql() throws Exception {
        var env=new org.springframework.mock.env.MockEnvironment();
        env.getPropertySources().addLast(new org.springframework.core.io.support.ResourcePropertySource("classpath:application.properties"));
        var mongo=mock(org.springframework.data.mongodb.core.MongoTemplate.class);
        var sql=mock(org.springframework.jdbc.core.simple.JdbcClient.class);
        try(var context=new org.springframework.context.annotation.AnnotationConfigApplicationContext()) {
            context.setEnvironment(env);
            context.registerBean(org.springframework.data.mongodb.core.MongoTemplate.class,()->mongo);
            context.registerBean(org.springframework.jdbc.core.simple.JdbcClient.class,()->sql);
            context.register(LichSuTuVan_Store.class,LichSuTuVan_Service.class,DonLichSuTuVan_Job.class);
            context.refresh();
            assertThat(env.getProperty("app.history.enabled",Boolean.class)).isFalse();
            assertThat(env.getProperty("app.history.cleanup-enabled",Boolean.class)).isFalse();
            var off=context.getBean(LichSuTuVan_Service.class);
            assertThat(off.customer(customer)).isFalse();
            org.assertj.core.api.Assertions.assertThatThrownBy(()->off.save(customer,"C",key,"COD",Instant.now(),
                new TuVan_Service.TraLoi("FAQ","FAQ",null,null,null,null)))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
            context.getBean(DonLichSuTuVan_Job.class).run();
            verify(mongo).setApplicationContext(context);
            verifyNoMoreInteractions(mongo,sql);
        }
    }

    @Test void filterBothSidesAndExcludeAdmin() {
        var reply=new TuVan_Service.TraLoi("FAQ","OTP 123456",null,null,null,null);
        assertThat(service.save(customer,"C",key,"COD",Instant.now(),reply)).contains("chưa được lưu");
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"),new SimpleGrantedAuthority("ROLE_ADMIN")))
            .when(customer).getAuthorities();
        assertThat(service.customer(customer)).isFalse();
        verifyNoInteractions(store);
        service.stop();
    }
    @Test void slowStoreDoesNotExhaustChatThreads() throws Exception {
        var entered=new CountDownLatch(2);
        var release=new CountDownLatch(1);
        var at=Instant.now();
        when(store.append(eq(0L),eq("C"),eq(key),eq("COD"),eq(at),eq("FAQ"),any(Instant.class))).thenAnswer(invocation->{
            entered.countDown();
            release.await(5,TimeUnit.SECONDS);
            return LichSuTuVan_Store.KetQua.SAVED;
        });
        var reply=new TuVan_Service.TraLoi("FAQ","FAQ",null,null,null,null);
        Callable<String> ask=()->service.save(customer,"C",key,"COD",at,reply);
        try(var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var first=pool.submit(ask);
            var second=pool.submit(ask);
            try {
                assertThat(entered.await(3,TimeUnit.SECONDS)).isTrue();
                assertThat(ask.call()).contains("Chưa lưu");
                assertThat(first.get(2,TimeUnit.SECONDS)).contains("Chưa xác nhận");
                assertThat(second.get(2,TimeUnit.SECONDS)).contains("Chưa xác nhận");
            } finally {release.countDown();}
        } finally {service.stop();}
    }
}
