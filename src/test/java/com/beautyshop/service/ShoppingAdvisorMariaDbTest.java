package com.beautyshop.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.apache.commons.csv.CSVFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties={"app.ai.enabled=false","app.ai.index-initial-delay=3600000"})
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named="QA_SHOPPING_ADVISOR",matches="true")
@Transactional
@com.beautyshop.integration.QuanTriFixture
class ShoppingAdvisorMariaDbTest {
    @Autowired JdbcClient jdbc;
    @Autowired KienThucSanPham_Service admin;
    @Autowired TuVan_Service chat;
    @Autowired org.springframework.test.web.servlet.MockMvc web;

    private void approveFixture(long id) {
        String sku=jdbc.sql("SELECT b.sku FROM bien_the_san_pham b JOIN kien_thuc_san_pham k USING(ma_san_pham) WHERE k.ma=? LIMIT 1")
            .param(id).query(String.class).single();
        var row=admin.knowledge(sku,"","DRAFT","",0).rows().stream()
            .filter(r->((Number)r.get("ma")).longValue()==id).findFirst().orElseThrow();
        admin.reviewBatch(List.of(new KienThucSanPham_Service.Selection(id,row.get("snapshot").toString(),true)),true);
    }

    @Test void approvedCatalogAndLivePrices() throws Exception {
        assertThat(jdbc.sql("SELECT DATABASE()").query(String.class).single()).startsWith("qa_data_ai02_");
        var ids=new HashMap<String,Long>();
        var brands=new HashMap<String,Long>();
        var categories=new HashMap<String,Long>();
        var text=Files.readString(Path.of("docs/data/product-research.csv")).replaceFirst("^\uFEFF","");
        try(var csv=CSVFormat.RFC4180.builder().setHeader().setSkipHeaderRecord(true).get().parse(new java.io.StringReader(text))){
            for(var row:csv){
                String brand=row.get("brand"),category=row.get("category"),slug="demo-"+row.get("research_id").toLowerCase(Locale.ROOT);
                long brandId=brands.computeIfAbsent(brand,k->lookup("thuong_hieu",brand,brands.size()));
                long categoryId=categories.computeIfAbsent(category,k->lookup("danh_muc",category,categories.size()));
                long id=ids.computeIfAbsent(slug,k->{
                    jdbc.sql("INSERT INTO san_pham(ma_thuong_hieu,ma_danh_muc,ten_san_pham,duong_dan) VALUES(?,?,?,?)")
                        .params(brandId,categoryId,row.get("product_name"),slug).update();
                    return jdbc.sql("SELECT ma_san_pham FROM san_pham WHERE duong_dan=?").param(slug).query(Long.class).single();
                });
                String sku=row.get("variant_sku");
                jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho,url_hinh_anh) VALUES(?,?,?,?,?,?)")
                    .params(id,sku,row.get("variant_label"),Integer.parseInt(row.get("demo_price_vnd")),sku.equals("DEMO-013")?0:5,
                        "/product-images/"+sku+"/main.png").update();
            }
        }
        var data=Files.readAllBytes(Path.of("docs/qa/DATA-AI-02/data-ai-01-review.csv"));
        var upload=new MockMultipartFile("file","data.csv","text/csv",data);
        var security=org.springframework.security.core.context.SecurityContextHolder.getContext();
        var preview=admin.preview(upload);
        assertThat(preview.errors()).isEmpty();
        var session=new org.springframework.mock.web.MockHttpSession();
        var mvc=org.springframework.test.web.servlet.result.MockMvcResultMatchers.status();
        var endpoint="/admin/ai/knowledge/preview";
        web.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(endpoint)
            .file(upload)).andExpect(mvc.isForbidden());
        web.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(endpoint)
            .file(upload).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("buyer").roles("CUSTOMER"))
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())).andExpect(mvc.isForbidden());
        org.springframework.security.core.context.SecurityContextHolder.setContext(security);
        var page=web.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/admin/ai/knowledge/preview")
            .file(upload).session(session).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(mvc.isOk()).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Lưu nháp"))).andReturn();
        web.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/admin/ai/knowledge/draft")
            .param("previewId",(String)page.getModelAndView().getModel().get("previewId"))
            .session(session).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(mvc.is3xxRedirection());
        org.springframework.security.core.context.SecurityContextHolder.setContext(security);
        assertThat(chat.hoi("Thành phần DEMO-006?").noiDung()).contains("Chưa đủ");
        // Only approve evidence created by this fixture. Other suites deliberately retain blocked drafts.
        for(long id:jdbc.sql("SELECT ma FROM kien_thuc_san_pham WHERE trang_thai='DRAFT' AND ma_san_pham IN (:products)")
                .param("products",ids.values()).query(Long.class).list())
            approveFixture(id);
        assertThat(chat.hoi("Sữa rửa mặt cho da dầu").products()).extracting("sku").contains("DEMO-006");
        assertThat(chat.hoi("DEMO-002 dưỡng ẩm cho da dầu?").products()).extracting("sku").contains("DEMO-002");
        assertThat(chat.hoi("Thành phần DEMO-006?").noiDung()).containsIgnoringCase("niacinamide");
        assertThat(chat.hoi("Loại da DEMO-030?").noiDung()).contains("Chưa đủ");
        assertThat(chat.hoi("Cách dùng DEMO-030?").noiDung()).contains("Chưa đủ");
        assertThat(chat.hoi("Thành phần DEMO-031?").noiDung()).contains("Chưa đủ");
        assertThat(chat.hoi("Loại da DEMO-031?").noiDung()).contains("Chưa đủ");
        assertThat(chat.hoi("Thành phần DEMO-006 dưới 1 đồng?").products()).isEmpty();
        var comparison=chat.hoi("So sánh DEMO-026 và DEMO-026-B");
        assertThat(comparison.products()).extracting("sku").containsExactlyInAnyOrder("DEMO-026","DEMO-026-B");
        assertThat(comparison.products()).extracting("priceVnd").doesNotHaveDuplicates();
        assertThat(comparison.products()).extracting("imageUrl").doesNotHaveDuplicates();
        assertThat(comparison.getCitations()).allMatch(s->s.startsWith("https://www.vanicream.com/"));
        var concern=KienThucSanPham_Service.HEADER+"\nDEMO-003,https://www.cerave.com/sunscreen/invisible-mineral-sunscreen,US,2026-01-01,,,da dễ nổi mụn,,,,,,,\n";
        var byConcern=admin.preview(new MockMultipartFile("file","source.csv","text/csv",concern.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        assertThat(byConcern.errors()).isEmpty();
        admin.save(byConcern);
        approveFixture(jdbc.sql("SELECT ma FROM kien_thuc_san_pham WHERE truong='skin_concerns_vi' AND ma_san_pham=?")
            .param(ids.get("demo-r003")).query(Long.class).single());
        assertThat(chat.hoi("Kem chống nắng cho da dễ nổi mụn").products()).extracting("sku").contains("DEMO-003");
        assertThat(chat.hoi("DEMO-003 có trị mụn?").noiDung()).doesNotContain("giúp trị mụn");
        assertThat(chat.hoi("DEMO-013 còn hàng không?").products()).singleElement().satisfies(p->assertThat(p.availability()).isZero());
        assertThat(chat.hoi("Đổi trả trong bao lâu?").url()).isNotNull();
        assertThat(chat.hoi("aaaa").products()).isEmpty();
        var first=chat.hoi("Tôi da dầu.");
        var context=NguCanhTuVan.start("A","thread").next("Tôi da dầu.",first);
        String continued=context.question("Kem chống nắng dưới 400 nghìn.");
        assertThat(continued).contains("da dầu");
        var recommendations=chat.hoi(continued);
        assertThat(recommendations.products()).allMatch(p->p.priceVnd().intValue()<400000 && p.skin().contains("da dầu"));
        var shortlist=context.next("Kem chống nắng dưới 400 nghìn.",recommendations);
        var follow=shortlist.question("Trong những loại đó, loại nào phù hợp nhất?");
        assertThat(follow).contains("chống nắng","dưới 400000","da dầu");
        var last=shortlist.next("Trong những loại đó, loại nào phù hợp nhất?",chat.hoi(follow))
            .question("Loại nào có thành phần niacinamide?");
        assertThat(last).contains("chống nắng","dưới 400000","da dầu");
        assertThat(context.usable("B","thread")).isFalse();
        assertThat(context.usable("A","other")).isFalse();
        assertThat(context.next("so sánh",comparison).question("Loại nào nhẹ mặt nhất?")).contains("DEMO-026-B");
    }

    private long lookup(String table,String name,int n){
        String slug="advisor-"+n;
        jdbc.sql("INSERT INTO "+table+"(ten_"+table+",duong_dan) VALUES(?,?)").params(name,slug).update();
        return jdbc.sql("SELECT ma_"+table+" FROM "+table+" WHERE duong_dan=?").param(slug).query(Long.class).single();
    }
}
