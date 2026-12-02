package com.beautyshop.service;

import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties={"app.ai.enabled=true","app.ai.provider=openai","app.ai.openai.api-key=","app.ai.vector.native=true"})
@EnabledIfEnvironmentVariable(named="QA_VECTOR_NATIVE",matches="true|false")
class VectorMariaDbTest {
    @Autowired ChiMucVector_Repository store;
    @Autowired TuVan_Service chat;
    @Autowired org.springframework.jdbc.core.simple.JdbcClient jdbc;
    @Test void fixture() {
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
        assertThat(store.search(v)).containsExactly("product:serum:0");
        store.apply(store.prepare(docs,embedding));
        verify(embedding,times(1)).embed(List.of("Serum"));
        String table = Boolean.parseBoolean(System.getenv("QA_VECTOR_NATIVE"))
            ? "chi_muc_tu_van" : "chi_muc_tu_van_json";
        for (String metadata : List.of("mo_hinh='old-model'", "so_chieu=768")) {
            jdbc.sql("UPDATE " + table + " SET " + metadata + " WHERE ma_doan=?").param("product:serum:0").update();
            assertThat(store.search(v)).isEmpty();
            store.apply(store.prepare(docs, embedding));
            assertThat(store.search(v)).containsExactly("product:serum:0");
        }
        verify(embedding, times(3)).embed(List.of("Serum"));
        assertThatThrownBy(() -> store.search(new float[4])).isInstanceOfAny(IllegalArgumentException.class, org.springframework.dao.InvalidDataAccessApiUsageException.class);
        store.apply(store.prepare(List.of(),embedding));
        assertThat(store.search(v)).isEmpty();
    }
}
