package com.beautyshop.service;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties={"app.ai.enabled=true","app.ai.provider=openai","app.ai.openai.api-key=","app.ai.vector.native=${QA_VECTOR_NATIVE:false}"})
@EnabledIfEnvironmentVariable(named="QA_VECTOR_NATIVE",matches="true|false")
class VectorMariaDbTest {
    @Autowired ChiMucVector_Repository store;
    @Autowired TuVan_Service chat;
    @Autowired org.springframework.jdbc.core.simple.JdbcClient jdbc;
    @Test void fixture() throws Exception {
        assertThat(chat.hoi("Đổi trả trong bao lâu?").aiKhongKhaDung()).isTrue();
        for (String q : List.of("bán chạy nhất","yêu thích nhất","đánh giá cao nhất")) {
            var answer = chat.hoi(q);
            assertThat(answer.rankingCriteria()).isNotBlank();
            assertThat(answer.rankingDate()).isNotNull();
            assertThat(answer.products()).hasSizeLessThanOrEqualTo(5);
        }
        assertThat(store.hoatDong()).isTrue();
        var embedding = mock(EmbeddingModel.class);
        float[] v = new float[1536];
        v[1]=1;
        when(embedding.embed(List.of("Serum"))).thenReturn(List.of(v));
        var docs = List.of(new Document("product:serum:0","Serum",Map.of("slug","serum","sku","QA")));
        store.apply(store.prepare(docs,embedding));
        assertThat(store.search(v)).singleElement().satisfies(hit -> {
            assertThat(hit.id()).isEqualTo("product:serum:0");
            assertThat(hit.diem()).isCloseTo(1.0, within(0.0001));
        });
        float[] q = new float[1536];
        q[0] = (float) Math.sqrt(0.84);
        q[1] = 0.4f;
        assertThat(store.search(q)).singleElement().satisfies(hit -> {
            assertThat(hit.hash()).isEqualTo(ChiMucVector_Repository.hash("Serum"));
            assertThat(hit.diem()).isCloseTo(0.4, within(0.0001));
        });
        store.apply(store.prepare(docs,embedding));
        verify(embedding,times(1)).embed(List.of("Serum"));
        boolean nativeVector = Boolean.parseBoolean(System.getenv("QA_VECTOR_NATIVE"));
        String table = nativeVector ? "chi_muc_tu_van" : "chi_muc_tu_van_json";
        int cotNguon = jdbc.sql("""
            SELECT COUNT(*) FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = ?
            AND column_name IN ('loai_nguon','ma_nguon','thu_tu')
            """).param(table).query(Integer.class).single();
        assertThat(cotNguon).isEqualTo(nativeVector ? 0 : 3);
        for (String metadata : List.of("mo_hinh='old-model'", "so_chieu=768")) {
            jdbc.sql("UPDATE " + table + " SET " + metadata + " WHERE ma_doan=?").param("product:serum:0").update();
            assertThat(store.search(v)).isEmpty();
            store.apply(store.prepare(docs, embedding));
            assertThat(store.search(v)).extracting(ChiMucVector_Repository.KetQua::id).containsExactly("product:serum:0");
        }
        verify(embedding, times(3)).embed(List.of("Serum"));
        assertThatThrownBy(() -> store.search(new float[4])).isInstanceOfAny(IllegalArgumentException.class, org.springframework.dao.InvalidDataAccessApiUsageException.class);
        int vectorsBeforeClear=jdbc.sql("SELECT COUNT(*) FROM "+table).query(Integer.class).single();
        assertThat(vectorsBeforeClear).isOne();
        store.apply(store.prepare(List.of(),embedding));
        assertThat(store.search(v)).isEmpty();
        if("BEAUTYSHOP-FINAL-ACCEPTANCE-01".equals(System.getenv("MASTER_QA_TASK"))) {
            java.nio.file.Files.writeString(java.nio.file.Path.of("docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/vector-provider-calls.json"),
                "{\"scope\":\"VectorMariaDbTest\",\"mock_embedding_batch_calls\":"+mockingDetails(embedding).getInvocations().stream().filter(i->i.getMethod().getName().equals("embed")).count()+",\"live_calls\":0,\"unchanged_hash_batch_calls\":1,\"model_dimension_reembed_total\":3,\"vectors_before_clear\":"+vectorsBeforeClear+",\"vectors_after_clear\":0}");
        }
    }
}
