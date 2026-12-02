package com.beautyshop.service;

import com.beautyshop.ai.RagProvider;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties={"app.ai.enabled=true","app.ai.provider=openai","app.ai.vector.native=${QA_VECTOR_NATIVE:false}",
    "app.ai.index-initial-delay=100","app.ai.index-delay=100"})
@EnabledIfEnvironmentVariable(named="QA_KNOWLEDGE",matches="true")
@org.springframework.test.annotation.DirtiesContext
class DongBoTuDongMariaDbTest {
    @Autowired JdbcClient jdbc;
    @Autowired TransactionTemplate tx;
    @Autowired TuVan_Service chat;
    @MockitoBean RagProvider provider;

    @Test void schedulerFindsCommittedProductWithoutAdminReindex() {
        assertThat(jdbc.sql("SELECT DATABASE()").query(String.class).single()).startsWith("qa_data_ai02_");
        String id=UUID.randomUUID().toString().substring(0,6),slug="scheduled-"+id,sku="QA-"+id;
        float[] v=new float[1536];v[0]=1;
        var embed=mock(EmbeddingModel.class);
        when(provider.embedding()).thenReturn(embed);
        when(embed.embed(anyString())).thenReturn(v);
        when(embed.embed(org.mockito.ArgumentMatchers.<String>anyList())).thenAnswer(args->
            Collections.nCopies(((List<?>)args.getArgument(0)).size(),v));
        var model=mock(org.springframework.ai.chat.model.ChatModel.class);
        when(provider.chat()).thenReturn(model);
        when(model.call(anyString())).thenReturn("1");
        tx.executeWithoutResult(status->{
            long brand=jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES(?,?) RETURNING ma_thuong_hieu")
                .params("Brand "+id,slug).query(Long.class).single();
            long cat=jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES(?,?) RETURNING ma_danh_muc")
                .params("Category "+id,slug).query(Long.class).single();
            long product=jdbc.sql("INSERT INTO san_pham(ma_thuong_hieu,ma_danh_muc,ten_san_pham,duong_dan) VALUES(?,?,?,?) RETURNING ma_san_pham")
                .params(brand,cat,"Product "+id,slug).query(Long.class).single();
            jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES(?,?,'QA',1000,5)")
                .params(product,sku).update();
        });
        org.awaitility.Awaitility.await().atMost(java.time.Duration.ofSeconds(20)).untilAsserted(()->
            assertThat(jdbc.sql("SELECT trang_thai FROM dong_bo_tri_thuc WHERE slug=?").param(slug).query(String.class).single())
                .isEqualTo("READY"));
        for(String query:List.of(sku,"Product "+id,"Brand "+id,"Category "+id))
            assertThat(chat.hoi(query).products()).extracting("sku").contains(sku);
        verify(embed,atLeastOnce()).embed(org.mockito.ArgumentMatchers.<String>anyList());
    }
}
