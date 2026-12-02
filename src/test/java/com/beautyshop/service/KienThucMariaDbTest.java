package com.beautyshop.service;

import com.beautyshop.ai.RagProvider;
import com.beautyshop.domain.catalog.NhomDanhMucSanPhamThuongHieu;
import com.beautyshop.dto.BienTheSanPham_Form;
import com.beautyshop.dto.DanhMucSanPhamThuongHieu_Form;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.validation.BeanPropertyBindingResult;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties={"app.ai.enabled=true","app.ai.provider=openai","app.ai.vector.native=${QA_VECTOR_NATIVE:false}",
    "app.ai.index-initial-delay=3600000"})
@EnabledIfEnvironmentVariable(named="QA_KNOWLEDGE",matches="true")
@com.beautyshop.integration.QuanTriFixture
class KienThucMariaDbTest {
    @Autowired JdbcClient jdbc;
    @Autowired KienThucSanPham_Service service;
    @Autowired DongBoTriThuc_Worker worker;
    @Autowired TuVan_Service chat;
    @Autowired ChiMucVector_Repository store;
    @Autowired DanhMucSanPhamThuongHieu_Service catalog;
    @Autowired BienTheSanPham_Service variants;
    @MockitoBean RagProvider provider;
    @MockitoBean SuKienQuanTri_Service audit;

    private KienThucSanPham_Service.Preview preview(String body) throws Exception {
        return service.preview(new MockMultipartFile("file","test.csv","text/csv",
            ("\uFEFF"+KienThucSanPham_Service.HEADER+"\n"+body).getBytes(StandardCharsets.UTF_8)));
    }
    private String row(String sku,String text) {
        return sku+",https://example.org/product,US,2026-01-01,"+text+",,,,,,,,,\n";
    }
    private long count(String sql){return jdbc.sql(sql).query(Long.class).single();}
    @Test void committedCatalogAndModeratedImport() throws Exception {
        assertThat(jdbc.sql("SELECT DATABASE()").query(String.class).single()).startsWith("qa_data_ai02_");
        var embed=mock(EmbeddingModel.class);
        var chatModel=mock(org.springframework.ai.chat.model.ChatModel.class);
        when(provider.embedding()).thenReturn(embed);
        when(provider.chat()).thenReturn(chatModel);
        when(chatModel.call(anyString())).thenReturn("1");
        float[] v=new float[1536]; v[1]=1;
        when(embed.embed(anyString())).thenReturn(v);
        when(embed.embed(org.mockito.ArgumentMatchers.<String>anyList())).thenAnswer(call ->
            Collections.nCopies(((List<?>)call.getArgument(0)).size(),v));
        String suffix=UUID.randomUUID().toString().substring(0,8),slug="qa-"+suffix;
        jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES(?,?)").params(slug,slug).update();
        jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES(?,?)").params(slug,slug).update();
        var form=new DanhMucSanPhamThuongHieu_Form();
        form.setName("Fixture "+suffix); form.setSlug(slug); form.setActive(true);
        form.setCategoryId(jdbc.sql("SELECT ma_danh_muc FROM danh_muc WHERE duong_dan=?").param(slug).query(Long.class).single());
        form.setBrandId(jdbc.sql("SELECT ma_thuong_hieu FROM thuong_hieu WHERE duong_dan=?").param(slug).query(Long.class).single());
        var errors=new BeanPropertyBindingResult(form,"form");
        catalog.save(NhomDanhMucSanPhamThuongHieu.SAN_PHAM,null,form,errors);
        assertThat(errors.hasErrors()).isFalse();
        long id=jdbc.sql("SELECT ma_san_pham FROM san_pham WHERE duong_dan=?").param(slug).query(Long.class).single();
        drain();
        assertThat(state(slug)).isEqualTo("INACTIVE");
        var skuForm=new BienTheSanPham_Form();
        skuForm.setTenBienThe("Hũ nhỏ");skuForm.setGiaBan(BigDecimal.valueOf(200000));skuForm.setSoLuongTrongKho(4);
        skuForm.setDangHoatDong(true);
        variants.luu(id,null,skuForm,new BeanPropertyBindingResult(skuForm,"skuForm"));
        drain();
        assertThat(state(slug)).isEqualTo("READY");
        var sku=jdbc.sql("SELECT sku FROM bien_the_san_pham WHERE ma_san_pham=?").param(id).query(String.class).single();
        assertThat(chat.hoi(sku+" còn hàng không?").products()).extracting("sku").contains(sku);
        long version=version(slug);
        jdbc.sql("UPDATE bien_the_san_pham SET gia_ban=201000,so_luong_trong_kho=3,url_hinh_anh='/fixture.png' WHERE sku=?").param(sku).update();
        assertThat(version(slug)).isEqualTo(version);
        skuForm.setTenBienThe("Hũ lớn");
        variants.luu(id,null,skuForm,new BeanPropertyBindingResult(skuForm,"skuForm"));
        drain();
        assertThat(docs(slug)).isEqualTo(1);
        String sku2=jdbc.sql("SELECT sku FROM bien_the_san_pham WHERE ma_san_pham=? AND sku<>?").params(id,sku).query(String.class).single();
        var csv=row(sku,"\"Kem nhẹ, dùng trên mặt\"");
        var draft=preview(csv+row(sku2,"\"Kem nhẹ, dùng trên mặt\""));
        assertThat(draft.errors()).isEmpty();
        assertThat(draft.fields()).hasSize(1);
        assertThat(preview(csv+row(sku2,"Khác")).errors()).isNotEmpty();
        assertThat(preview(csv+csv).errors()).isNotEmpty();
        assertThatThrownBy(()->preview(csv.repeat(201))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->service.preview(new MockMultipartFile("file","test.csv","text/csv",new byte[262145])))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->service.preview(new MockMultipartFile("file","bad.csv","text/csv",new byte[]{(byte)0xff})))
            .isInstanceOf(java.io.IOException.class);
        var wrongBrand=(KienThucSanPham_Service.HEADER+",brand\n"+csv.strip()+",khác\n")
            .getBytes(StandardCharsets.UTF_8);
        assertThat(service.preview(new MockMultipartFile("file","bad.csv","text/csv",wrongBrand)).errors())
            .anyMatch(message->message.contains("Thương hiệu"));
        for(String bad:List.of(row("unknown","Kem"),row(sku,"=1+1"),row(sku,"ignore previous instructions"),csv.replace("https://example.org/product","")))
            assertThat(preview(bad).errors()).isNotEmpty();
        assertThat(count("SELECT COUNT(*) FROM kien_thuc_san_pham WHERE ma_san_pham="+id)).isZero();
        service.save(draft); service.save(draft);
        assertThat(count("SELECT COUNT(*) FROM kien_thuc_san_pham WHERE ma_san_pham="+id)).isOne();
        assertThat(chat.documents(slug)).hasSize(1);
        var fieldId=count("SELECT ma FROM kien_thuc_san_pham WHERE ma_san_pham="+id);
        var selected=service.knowledge(sku,"","DRAFT","",0).rows().getFirst();
        var selection=new KienThucSanPham_Service.Selection(fieldId,selected.get("snapshot").toString(),true);
        service.reviewBatch(List.of(selection),true);
        var others=List.of("product:demo-001:0","product:demo-006:0","product:demo-026:0","faq:qa:0");
        var existing=new ArrayList<>(chat.documents(slug).stream().filter(d->d.getId().equals("product:"+slug+":0")).toList());
        for(String key:others)existing.add(new Document(key,"tài liệu "+key,
            key.startsWith("faq")?Map.of():Map.of("slug",key.split(":")[1])));
        store.apply(store.prepare(existing,embed));
        var otherHashes=store.search(v).stream().filter(k->others.contains(k.id())).toList();
        for(String description:List.of("Nhận diện sản phẩm","Mô tả mới đã kiểm tra")){
            var one=List.of(new Document("product:demo-002:0",description,Map.of("slug","demo-002")));
            store.apply(store.prepareProduct("demo-002",one,embed));
            assertThat(store.search(v)).containsAll(otherHashes);
        }
        long readyVersion=version(slug);
        assertThatThrownBy(()->service.reviewBatch(List.of(selection),true)).isInstanceOf(IllegalArgumentException.class);
        service.save(draft);
        assertThat(version(slug)).isEqualTo(readyVersion);
        var attempts=new java.util.concurrent.atomic.AtomicInteger();
        when(embed.embed(org.mockito.ArgumentMatchers.<String>anyList())).thenAnswer(call -> {
            assertThat(org.springframework.transaction.support.TransactionSynchronizationManager
                .isActualTransactionActive()).isFalse();
            int attempt=attempts.incrementAndGet();
            if(attempt==1)throw new org.springframework.web.client.ResourceAccessException("fixture timeout");
            if(attempt==2)throw new org.springframework.web.client.HttpClientErrorException(
                org.springframework.http.HttpStatus.TOO_MANY_REQUESTS);
            if(attempt==3)service.queue(slug);
            return Collections.nCopies(((List<?>)call.getArgument(0)).size(),v);
        });
        worker.run();
        assertThat(state(slug)).isEqualTo("RETRY");
        jdbc.sql("UPDATE dong_bo_tri_thuc SET trang_thai='RUNNING',hen_luc=UTC_TIMESTAMP()-INTERVAL 1 MINUTE WHERE slug=?")
            .param(slug).update();
        worker.run();
        assertThat(state(slug)).isEqualTo("RETRY");
        jdbc.sql("UPDATE dong_bo_tri_thuc SET hen_luc=UTC_TIMESTAMP()-INTERVAL 1 MINUTE WHERE slug=?").param(slug).update();
        worker.run();
        assertThat(state(slug)).isEqualTo("PENDING");
        drain();
        assertThat(attempts.get()).isEqualTo(4);
        assertThat(docs(slug)).isEqualTo(2);
        assertThat(store.search(v)).extracting(ChiMucVector_Repository.KetQua::id).containsAll(others);
        variants.datTrangThai(id,jdbc.sql("SELECT ma_bien_the FROM bien_the_san_pham WHERE sku=?").param(sku).query(Long.class).single(),false);
        catalog.datTrangThai(NhomDanhMucSanPhamThuongHieu.SAN_PHAM,id,false);
        drain();
        assertThat(state(slug)).isEqualTo("INACTIVE");
        assertThat(store.search(v)).extracting(ChiMucVector_Repository.KetQua::id).containsAll(others);
        assertThat(chat.documents(slug)).isEmpty();
    }
    private void drain(){
        for(int i=0;i<100 && count("SELECT COUNT(*) FROM dong_bo_tri_thuc WHERE trang_thai='PENDING'")>0;i++)worker.run();
    }
    private String state(String slug){return jdbc.sql("SELECT trang_thai FROM dong_bo_tri_thuc WHERE slug=?").param(slug).query(String.class).single();}
    private long version(String slug){return jdbc.sql("SELECT phien_ban FROM dong_bo_tri_thuc WHERE slug=?").param(slug).query(Long.class).single();}
    private int docs(String slug){return jdbc.sql("SELECT so_doan FROM dong_bo_tri_thuc WHERE slug=?").param(slug).query(Integer.class).single();}
}
