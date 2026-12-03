package com.beautyshop.service;

import com.beautyshop.integration.QuanTriFixture;
import com.beautyshop.service.KienThucSanPham_Service.Selection;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Opt-in; the URL is fixed to a dedicated QA schema before Flyway or any fixture writes. */
@SpringBootTest(properties={
    "spring.datasource.url=${DB_URL}",
    "app.ai.enabled=false", "app.ai.index-initial-delay=3600000", "app.history.enabled=false",
    "app.promo.enabled=false", "app.account.mail-enabled=false"})
@AutoConfigureMockMvc(print=org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named="QA_KNOWLEDGE_BULK",matches="true")
@EnabledIfEnvironmentVariable(named="DB_URL",matches="jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/qa_data_ai02_[a-z0-9_]+")
@QuanTriFixture
class KienThucBulkMariaDbTest {
    @Autowired JdbcClient jdbc;
    @Autowired KienThucSanPham_Service service;
    @Autowired MockMvc mvc;
    @Autowired PlatformTransactionManager manager;
    long product;String sku;String slug;

    @BeforeEach void fixture() {
        assertThat(jdbc.sql("SELECT DATABASE()").query(String.class).single()).startsWith("qa_data_ai02_");
        slug="bulk-"+UUID.randomUUID().toString().substring(0,8);sku=slug.toUpperCase(Locale.ROOT);
        long brand=jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES(?,?) RETURNING ma_thuong_hieu")
            .params(slug,slug).query(Long.class).single();
        long category=jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES(?,?) RETURNING ma_danh_muc")
            .params(slug,slug).query(Long.class).single();
        product=jdbc.sql("INSERT INTO san_pham(ma_danh_muc,ma_thuong_hieu,ten_san_pham,duong_dan) VALUES(?,?,?,?) RETURNING ma_san_pham")
            .params(category,brand,"Sản phẩm "+slug,slug).query(Long.class).single();
        jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES(?,?,'QA',100000,5)")
            .params(product,sku).update();
    }
    long draft(String field,String content) {
        return jdbc.sql("""
            INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,bam)
            VALUES(?,?,?,'https://example.org/product','US','2026-01-01',?) RETURNING ma
            """).params(product,field,content,ChiMucVector_Repository.hash(content)).query(Long.class).single();
    }
    Selection selection(long id,boolean verified) {
        SecurityContextHolder.setContext(org.springframework.security.test.context.TestSecurityContextHolder.getContext());
        var row=service.knowledge(sku,"","DRAFT","",0).rows().stream()
            .filter(r->((Number)r.get("ma")).longValue()==id).findFirst().orElseThrow();
        return new Selection(id,row.get("snapshot").toString(),verified);
    }
    String state(long id) { return jdbc.sql("SELECT trang_thai FROM kien_thuc_san_pham WHERE ma=?").param(id).query(String.class).single(); }
    long version() { return jdbc.sql("SELECT phien_ban FROM dong_bo_tri_thuc WHERE slug=?").param(slug).query(Long.class).single(); }
    long count(String sql) {return jdbc.sql(sql).query(Long.class).single();}

    @Test void approvesMultipleFieldsQueuesOnceAndAuditsEachField() {
        long first=draft("description_vi","Kem dưỡng"),second=draft("how_to_use_vi","Dùng buổi tối");
        long version=version();
        assertThat(service.reviewBatch(List.of(selection(first,true),selection(second,true)),true)).isEqualTo(2);
        assertThat(state(first)).isEqualTo("APPROVED");assertThat(state(second)).isEqualTo("APPROVED");
        assertThat(version()).isEqualTo(version+1);
        assertThat(count("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='KNOWLEDGE_APPROVE' AND ket_qua='SUCCESS' AND ma_doi_tuong IN ("+first+","+second+")")).isEqualTo(2);
        assertThat(jdbc.sql("SELECT nguoi_duyet FROM kien_thuc_san_pham WHERE ma=?").param(first).query(String.class).single())
            .isEqualTo("audit-fixture@example.invalid");
    }
    @Test void oneQueueEntryPerProductEvenAcrossTwoCallsInSameTransaction() {
        long first=draft("description_vi","Kem dưỡng"),second=draft("how_to_use_vi","Dùng buổi tối");
        var selections=List.of(selection(first,true),selection(second,true));long version=version();
        new TransactionTemplate(manager).executeWithoutResult(tx->{
            service.reviewBatch(List.of(selections.get(0)),true);
            service.reviewBatch(List.of(selections.get(1)),true);
        });
        assertThat(version()).isEqualTo(version+1);
    }
    @Test void queuesEachChangedProductExactlyOnceInOneBatch() {
        long first=draft("description_vi","Kem dưỡng"),second=draft("how_to_use_vi","Dùng buổi tối");
        var selections=new ArrayList<>(List.of(selection(first,true),selection(second,true)));
        String firstSlug=slug;long firstVersion=version();
        fixture();
        long third=draft("description_vi","Kem làm sạch");selections.add(selection(third,true));
        long secondVersion=version();
        service.reviewBatch(selections,true);
        assertThat(version()).isEqualTo(secondVersion+1);
        assertThat(jdbc.sql("SELECT phien_ban FROM dong_bo_tri_thuc WHERE slug=?").param(firstSlug).query(Long.class).single())
            .isEqualTo(firstVersion+1);
    }
    @Test void duplicateCsvOnlyCreatesOneDraftAndNeverApprovesOrQueues() throws Exception {
        String line=sku+",https://example.org/product,US,2026-01-01,Kem dưỡng,,,,,,,,,\n";
        var csv=new org.springframework.mock.web.MockMultipartFile("file","qa.csv","text/csv",
            (KienThucSanPham_Service.HEADER+"\n"+line).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var preview=service.preview(csv);assertThat(preview.errors()).isEmpty();long version=version();
        service.save(preview);service.save(preview);
        assertThat(count("SELECT COUNT(*) FROM kien_thuc_san_pham WHERE ma_san_pham="+product)).isOne();
        assertThat(service.knowledge(sku,"","DRAFT","",0).total()).isOne();
        assertThat(version()).isEqualTo(version);
        var repeated=new org.springframework.mock.web.MockMultipartFile("file","qa.csv","text/csv",
            (KienThucSanPham_Service.HEADER+"\n"+line+line).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertThat(service.preview(repeated).errors()).isNotEmpty();
    }
    @Test void rejectsManyAndKeepsPreviousApprovedEvidence() {
        long old=draft("description_vi","Bằng chứng cũ");service.reviewBatch(List.of(selection(old,true)),true);
        long first=draft("description_vi","Chưa đối chiếu"),second=draft("how_to_use_vi","Dữ liệu mâu thuẫn");
        long version=version();
        service.reviewBatch(List.of(selection(first,false),selection(second,false)),false);
        assertThat(state(first)).isEqualTo("REJECTED");assertThat(state(second)).isEqualTo("REJECTED");
        assertThat(state(old)).isEqualTo("APPROVED");assertThat(version()).isEqualTo(version);
    }
    @Test void replacesOnlyTheApprovedEvidenceForChosenField() {
        long old=draft("description_vi","Bằng chứng cũ"),untouched=draft("how_to_use_vi","Dùng buổi tối");
        service.reviewBatch(List.of(selection(old,true),selection(untouched,true)),true);
        long fresh=draft("description_vi","Bằng chứng mới");service.reviewBatch(List.of(selection(fresh,true)),true);
        assertThat(state(old)).isEqualTo("SUPERSEDED");assertThat(state(fresh)).isEqualTo("APPROVED");
        assertThat(state(untouched)).isEqualTo("APPROVED");
    }
    @Test void invalidSecondFieldRollsBackAllAndWritesFailedAudit() {
        long old=draft("description_vi","Bằng chứng cũ");service.reviewBatch(List.of(selection(old,true)),true);
        long first=draft("description_vi","Bằng chứng mới"),second=draft("how_to_use_vi","Chưa đối chiếu");
        long version=version();
        assertThatIllegalArgumentException().isThrownBy(()->service.reviewBatch(List.of(selection(first,true),selection(second,true)),true));
        assertThat(state(old)).isEqualTo("APPROVED");assertThat(state(first)).isEqualTo("DRAFT");
        assertThat(version()).isEqualTo(version);
        assertThat(count("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='KNOWLEDGE_APPROVE' AND ket_qua='FAILED' AND ma_doi_tuong IN ("+first+","+second+")")).isEqualTo(2);
    }
    @Test void downstreamFailureRollsBackSupersedeNewApprovalAuditAndQueue() {
        long old=draft("description_vi","Bằng chứng cũ");service.reviewBatch(List.of(selection(old,true)),true);
        long fresh=draft("description_vi","Bằng chứng mới");var selected=selection(fresh,true);long version=version();
        assertThatIllegalStateException().isThrownBy(()->new TransactionTemplate(manager).executeWithoutResult(tx->{
            service.reviewBatch(List.of(selected),true);
            assertThat(state(old)).isEqualTo("SUPERSEDED");
            throw new IllegalStateException("fixture rollback after writes");
        }));
        assertThat(state(old)).isEqualTo("APPROVED");assertThat(state(fresh)).isEqualTo("DRAFT");
        assertThat(version()).isEqualTo(version);
        assertThat(count("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='KNOWLEDGE_APPROVE' AND ket_qua='SUCCESS' AND ma_doi_tuong="+fresh)).isZero();
        assertThat(count("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='KNOWLEDGE_APPROVE' AND ket_qua='FAILED' AND ma_doi_tuong="+fresh)).isOne();
    }
    @Test void competingDraftsDuplicateIdsAndReplayCannotDoubleApproveOrQueue() {
        long first=draft("description_vi","Bằng chứng một"),second=draft("description_vi","Bằng chứng hai");
        var a=selection(first,true);var b=selection(second,true);long version=version();
        assertThatIllegalArgumentException().isThrownBy(()->service.reviewBatch(List.of(a,a),true));
        assertThatIllegalArgumentException().isThrownBy(()->service.reviewBatch(List.of(a,b),true));
        assertThat(version()).isEqualTo(version);
        service.reviewBatch(List.of(a),true);
        assertThatIllegalArgumentException().isThrownBy(()->service.reviewBatch(List.of(a),true));
        assertThatIllegalArgumentException().isThrownBy(()->service.reviewBatch(List.of(b),true));
        assertThat(version()).isEqualTo(version+1);assertThat(state(second)).isEqualTo("DRAFT");
    }
    @Test void concurrentReviewersWithSameBaselineHaveExactlyOneWinner() throws Exception {
        long first=draft("description_vi","Bằng chứng một"),second=draft("description_vi","Bằng chứng hai");
        var a=selection(first,true);var b=selection(second,true);long version=version();
        var authentication=SecurityContextHolder.getContext().getAuthentication();
        var barrier=new CyclicBarrier(2);
        try(var executor=Executors.newVirtualThreadPerTaskExecutor()) {
            var tasks=new ArrayList<Future<Boolean>>();
            for(var selection:List.of(a,b))tasks.add(executor.submit(()->{
                var context=SecurityContextHolder.createEmptyContext();context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
                try {barrier.await(10,TimeUnit.SECONDS);service.reviewBatch(List.of(selection),true);return true;}
                catch(IllegalArgumentException ex) {return false;}
                finally {SecurityContextHolder.clearContext();}
            }));
            int winners=0;for(var future:tasks)if(future.get(20,TimeUnit.SECONDS))winners++;
            assertThat(winners).isOne();
        }
        assertThat(version()).isEqualTo(version+1);
        assertThat(List.of(state(first),state(second))).containsExactlyInAnyOrder("APPROVED","DRAFT");
    }
    @Test void filtersGroupsAndPaginatesWithoutMultiplyingFieldsBySku() throws Exception {
        jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES(?,?,'QA',100000,1)")
            .params(product,sku+"-B").update();
        for(int i=0;i<53;i++)draft("description_vi","Mô tả "+i);
        var first=service.knowledge(sku,"Sản phẩm","DRAFT","description_vi",0);
        assertThat(first.total()).isEqualTo(53);assertThat(first.rows()).hasSize(50);assertThat(first.pages()).isEqualTo(2);
        assertThat(service.knowledge(sku,"","DRAFT","description_vi",1).rows()).hasSize(3);
        assertThat(service.knowledge(sku+"-B","","DRAFT","how_to_use_vi",0).total()).isZero();
        mvc.perform(get("/admin/ai/knowledge").param("sku",sku).param("jobState","FAILED"))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Chọn tất cả bản nháp trên trang")))
            .andExpect(content().string(containsString("name=\"items[49].id\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"items[50].id\""))))
            .andExpect(content().string(containsString("id=\"verification-dialog\"")))
            .andExpect(content().string(containsString("jobState=FAILED")))
            .andExpect(content().string(containsString("page=1")));
        jdbc.sql("UPDATE dong_bo_tri_thuc SET trang_thai='FAILED',loi='fixture' WHERE slug=?").param(slug).update();
        SecurityContextHolder.setContext(org.springframework.security.test.context.TestSecurityContextHolder.getContext());
        assertThat(service.status("FAILED")).anyMatch(r->slug.equals(r.get("slug")));
    }
    @Test void rendersOneDraftAndBlockedReasonWithSeparateVerificationAction() throws Exception {
        long id=draft("description_vi","Chưa đối chiếu nguồn");
        var selected=selection(id,false);
        mvc.perform(get("/admin/ai/knowledge").param("sku",sku).param("name","Sản phẩm")
                .param("state","DRAFT").param("field","description_vi"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("1 trường · Trang 1/1")))
            .andExpect(content().string(containsString("class=\"knowledge-filter-action\"")))
            .andExpect(content().string(containsString("id=\"verify-selected\"")))
            .andExpect(content().string(containsString("data-blocked-reason=\"Nội dung chưa đối chiếu")))
            .andExpect(content().string(containsString("class=\"verify-field\" name=\"items[0].verified\" value=\"true\" disabled=\"disabled\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"items[1].id\""))));
        // A blocked draft remains rejectable without verified, through the final confirmation page.
        mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf()).param("action","REJECT")
                .param("items[0].id",""+id).param("items[0].snapshot",selected.snapshot()).param("items[0].selected","true"))
            .andExpect(status().isOk()).andExpect(view().name("admin/chat/knowledge-confirm"));
        assertThat(state(id)).isEqualTo("DRAFT");
    }
    @Test void requiresPerFieldAttestationBeforeConfirmation() throws Exception {
        long id=draft("description_vi","Kem dưỡng");var selected=selection(id,false);
        mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf()).param("action","APPROVE")
            .param("items[0].id",""+id).param("items[0].snapshot",selected.snapshot()).param("items[0].selected","true"))
            .andExpect(redirectedUrl("/admin/ai/knowledge")).andExpect(flash().attributeExists("error"));
        assertThat(state(id)).isEqualTo("DRAFT");
    }
    @Test void allStatusFilterUsesContiguousDraftFormIndexesAndRejectsTamperedInput() throws Exception {
        long old=draft("description_vi","Kem dưỡng");service.reviewBatch(List.of(selection(old,true)),true);
        long fresh=draft("how_to_use_vi","Dùng buổi tối");var selected=selection(fresh,true);
        mvc.perform(get("/admin/ai/knowledge").param("sku",sku).param("state",""))
            .andExpect(status().isOk()).andExpect(content().string(containsString("name=\"items[0].id\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("name=\"items[1].id\""))));
        mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf()).param("action","APPROVE_ALL")
            .param("items[0].id",""+fresh).param("items[0].snapshot",selected.snapshot())
            .param("items[0].selected","true").param("items[0].verified","true"))
            .andExpect(redirectedUrl("/admin/ai/knowledge")).andExpect(flash().attributeExists("error"));
        assertThat(state(fresh)).isEqualTo("DRAFT");
    }
    @Test void approvalAndRejectionNeedExplicitConfirmationAndTokenCannotReplay() throws Exception {
        for(String action:List.of("APPROVE","REJECT")) {
            long id=draft("description_vi","Kem dưỡng "+action);var selected=selection(id,true);
            var session=new MockHttpSession();long version=version();
            var confirmation=mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf()).session(session)
                .param("action",action).param("items[0].id",""+id).param("items[0].snapshot",selected.snapshot())
                .param("items[0].selected","true").param("items[0].verified","true"))
                .andExpect(status().isOk()).andExpect(view().name("admin/chat/knowledge-confirm")).andReturn();
            String token=confirmation.getModelAndView().getModel().get("reviewToken").toString();
            assertThat(state(id)).isEqualTo("DRAFT");
            mvc.perform(post("/admin/ai/knowledge/review").with(csrf()).session(session).param("token",token))
                .andExpect(flash().attributeExists("error"));
            assertThat(state(id)).isEqualTo("DRAFT");
            mvc.perform(post("/admin/ai/knowledge/review").with(csrf()).session(session).param("token",token).param("confirmed","true"))
                .andExpect(redirectedUrl("/admin/ai/knowledge")).andExpect(flash().attributeExists("message"));
            assertThat(state(id)).isEqualTo(action.equals("APPROVE")?"APPROVED":"REJECTED");
            mvc.perform(post("/admin/ai/knowledge/review").with(csrf()).session(session).param("token",token).param("confirmed","true"))
                .andExpect(flash().attributeExists("error"));
            assertThat(version()).isEqualTo(version+(action.equals("APPROVE")?1:0));
        }
    }
    @Test void finalConfirmationChecksSnapshotAgainAndCannotUseAnotherSession() throws Exception {
        long id=draft("description_vi","Kem dưỡng");var selected=selection(id,true);var session=new MockHttpSession();
        var result=mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf()).session(session)
            .param("action","APPROVE").param("items[0].id",""+id).param("items[0].snapshot",selected.snapshot())
            .param("items[0].selected","true").param("items[0].verified","true")).andExpect(status().isOk()).andReturn();
        String token=result.getModelAndView().getModel().get("reviewToken").toString();
        mvc.perform(post("/admin/ai/knowledge/review").with(csrf()).session(session)
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("other-admin").roles("ADMIN"))
            .param("token",token).param("confirmed","true")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/admin/ai/knowledge/review").with(csrf()).param("token",token).param("confirmed","true"))
            .andExpect(flash().attributeExists("error"));
        jdbc.sql("UPDATE kien_thuc_san_pham SET noi_dung='Dữ liệu mới' WHERE ma=?").param(id).update();
        mvc.perform(post("/admin/ai/knowledge/review").with(csrf()).session(session).param("token",token).param("confirmed","true"))
            .andExpect(flash().attributeExists("error"));
        assertThat(state(id)).isEqualTo("DRAFT");
    }
    @Test void adminStillNeedsCsrfAndLegacyRouteCannotBypassReview() throws Exception {
        long id=draft("description_vi","Kem dưỡng");
        for(String path:List.of("/review/confirm","/review","/review/"+id,"/retry","/draft"))
            mvc.perform(post("/admin/ai/knowledge"+path)).andExpect(status().isForbidden());
        mvc.perform(post("/admin/ai/knowledge/review/"+id).with(csrf()).param("approve","true"))
            .andExpect(flash().attributeExists("error"));
        assertThat(state(id)).isEqualTo("DRAFT");
    }
    @Test @WithMockUser(roles="CUSTOMER") void customerCannotReadOrBulkWrite() throws Exception {
        mvc.perform(get("/admin/ai/knowledge")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/admin/ai/knowledge/review").with(csrf())).andExpect(status().isForbidden());
    }
    @Test @org.springframework.security.test.context.support.WithAnonymousUser
    void guestMustSignIn() throws Exception {
        mvc.perform(get("/admin/ai/knowledge")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(post("/admin/ai/knowledge/review/confirm").with(csrf())).andExpect(redirectedUrl("http://localhost/login"));
    }
}
