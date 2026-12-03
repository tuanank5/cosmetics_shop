package com.beautyshop.service;

import com.beautyshop.integration.QuanTriFixture;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
    "spring.datasource.url=${DB_URL}",
    "app.ai.enabled=false", "app.ai.index-initial-delay=3600000", "app.history.enabled=false",
    "app.promo.enabled=false", "app.account.mail-enabled=false"})
@AutoConfigureMockMvc(print=org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named="QA_KNOWLEDGE_BULK",matches="true")
@EnabledIfEnvironmentVariable(named="DB_URL",matches="jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/qa_data_ai02_[a-z0-9_]+")
@QuanTriFixture
class KienThucHaiAdminMariaDbTest {
    @Autowired JdbcClient jdbc;
    @Autowired MockMvc mvc;
    @Autowired UserDetailsService users;
    @Autowired KienThucSanPham_Service service;

    private record Reviewer(UserDetails user,long actor,long field,MockHttpSession session,String token) {}

    @Test void haiAdminKhacNhauXacNhanDongThoiChiMotNguoiThangVaAuditDungActor() throws Exception {
        assertThat(jdbc.sql("SELECT DATABASE()").query(String.class).single()).startsWith("qa_data_ai02_");
        String suffix=UUID.randomUUID().toString().substring(0,8),slug="two-admin-"+suffix,sku=slug.toUpperCase(Locale.ROOT);
        String secondEmail="qa-bulk-"+suffix+"@example.invalid";
        long secondActor=jdbc.sql("""
            INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro)
            VALUES(?,'disabled','QA Admin B','ADMIN') RETURNING ma_nguoi_dung
            """).param(secondEmail).query(Long.class).single();
        var firstUser=users.loadUserByUsername("audit-fixture@example.invalid");
        var secondUser=users.loadUserByUsername(secondEmail);
        long category=jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES(?,?) RETURNING ma_danh_muc")
            .params(slug,slug).query(Long.class).single();
        long brand=jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES(?,?) RETURNING ma_thuong_hieu")
            .params(slug,slug).query(Long.class).single();
        long product=jdbc.sql("""
            INSERT INTO san_pham(ma_danh_muc,ma_thuong_hieu,ten_san_pham,duong_dan)
            VALUES(?,?,?,?) RETURNING ma_san_pham
            """).params(category,brand,slug,slug).query(Long.class).single();
        jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES(?,?,'QA',100000,1)")
            .params(product,sku).update();
        var fields=new ArrayList<Long>();
        for(String content:List.of("Nguồn kiểm tra một","Nguồn kiểm tra hai"))fields.add(jdbc.sql("""
            INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,bam)
            VALUES(?,'description_vi',?,'https://example.org/qa','US','2026-01-01',?) RETURNING ma
            """).params(product,content,ChiMucVector_Repository.hash(content)).query(Long.class).single());
        var rows=service.knowledge(sku,"","DRAFT","",0).rows();
        var reviewers=new ArrayList<Reviewer>();
        for(int i=0;i<2;i++) {
            long field=fields.get(i);
            var row=rows.stream().filter(r->((Number)r.get("ma")).longValue()==field).findFirst().orElseThrow();
            UserDetails reviewer=i==0?firstUser:secondUser;
            var session=new MockHttpSession();
            var confirmation=mvc.perform(post("/admin/ai/knowledge/review/confirm").with(user(reviewer)).with(csrf()).session(session)
                .param("action","APPROVE").param("items[0].id",Long.toString(field))
                .param("items[0].snapshot",row.get("snapshot").toString())
                .param("items[0].selected","true").param("items[0].verified","true"))
                .andExpect(status().isOk()).andExpect(view().name("admin/chat/knowledge-confirm")).andReturn();
            reviewers.add(new Reviewer(reviewer,i==0?9100001:secondActor,field,session,
                confirmation.getModelAndView().getModel().get("reviewToken").toString()));
        }
        assertThat(jdbc.sql("SELECT COUNT(*) FROM kien_thuc_san_pham WHERE ma_san_pham=? AND trang_thai='DRAFT'")
            .param(product).query(Long.class).single()).isEqualTo(2);
        long before=version(slug);
        var barrier=new CyclicBarrier(2);
        var results=new ArrayList<MvcResult>();
        try(var executor=Executors.newVirtualThreadPerTaskExecutor()) {
            var futures=new ArrayList<Future<MvcResult>>();
            for(var reviewer:reviewers)futures.add(executor.submit(()->{
                barrier.await(10,TimeUnit.SECONDS);
                return submit(reviewer);
            }));
            for(var future:futures)results.add(future.get(25,TimeUnit.SECONDS));
        }
        assertThat(results.stream().filter(r->r.getFlashMap().containsKey("message")).count()).isOne();
        assertThat(results.stream().filter(r->r.getFlashMap().containsKey("error")).count()).isOne();
        assertThat(version(slug)).isEqualTo(before+1);
        for(int i=0;i<reviewers.size();i++) {
            var reviewer=reviewers.get(i);
            boolean won=results.get(i).getFlashMap().containsKey("message");
            assertThat(jdbc.sql("SELECT trang_thai FROM kien_thuc_san_pham WHERE ma=?").param(reviewer.field()).query(String.class).single())
                .isEqualTo(won?"APPROVED":"DRAFT");
            var audit=jdbc.sql("""
                SELECT ma_nguoi_thuc_hien,ket_qua,truoc,sau FROM nhat_ky_quan_tri
                WHERE ma_doi_tuong=? AND hanh_dong='KNOWLEDGE_APPROVE'
                """).param(reviewer.field()).query().singleRow();
            assertThat(((Number)audit.get("ma_nguoi_thuc_hien")).longValue()).isEqualTo(reviewer.actor());
            assertThat(audit.get("ket_qua")).isEqualTo(won?"SUCCESS":"FAILED");
            if(won) {assertThat(audit.get("truoc")).isEqualTo("0");assertThat(audit.get("sau")).isEqualTo("1");}
            assertThat(submit(reviewer).getFlashMap().containsKey("error")).isTrue();
        }
        assertThat(version(slug)).isEqualTo(before+1);
    }

    private long version(String slug) {
        return jdbc.sql("SELECT phien_ban FROM dong_bo_tri_thuc WHERE slug=?").param(slug).query(Long.class).single();
    }
    private MvcResult submit(Reviewer reviewer) throws Exception {
        return mvc.perform(post("/admin/ai/knowledge/review").with(user(reviewer.user())).with(csrf()).session(reviewer.session())
            .param("token",reviewer.token()).param("confirmed","true"))
            .andExpect(redirectedUrl("/admin/ai/knowledge")).andReturn();
    }
}
