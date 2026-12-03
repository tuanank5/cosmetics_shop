package com.beautyshop.ai;

import com.beautyshop.integration.QuanTriFixture;
import com.beautyshop.service.TuVan_Service;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"app.ai.enabled=true", "app.ai.provider=openai", "app.ai.openai.api-key=", "app.ai.vector.native=false"})
@AutoConfigureMockMvc(print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = "jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/openai04_qa")
class OpenAi04WebsiteTest {
    private static final String QUESTION = "Tôi có làn da dầu, dễ nổi mụn. BeautyShop hiện có sản phẩm nào phù hợp?";
    private static final AtomicInteger EMBEDDINGS = new AtomicInteger();
    private static final AtomicInteger SELECTIONS = new AtomicInteger();

    @Autowired JdbcClient jdbc;
    @Autowired MockMvc mvc;
    @Autowired TuVan_Service tuVan;
    @LocalServerPort int port;

    @TestConfiguration
    static class ProviderFixture {
        @Bean @Primary RagProvider fixtureProvider() {
            return new RagProvider(new EmbeddingModel() {
                @Override public int dimensions() { return 1536; }
                @Override public float[] embed(Document doc) { return embed(doc.getText()); }
                @Override public EmbeddingResponse call(EmbeddingRequest request) {
                    EMBEDDINGS.incrementAndGet();
                    var results = new java.util.ArrayList<Embedding>();
                    for (String text : request.getInstructions()) {
                        float score = text.contains("Fresh Face Wash") ? 0.42f
                            : text.contains("Daily Facial Cleanser") ? 0.48f : 0;
                        var v = new float[1536];
                        v[0] = text.startsWith("Tôi có làn da dầu") ? 1 : score;
                        v[1] = (float) Math.sqrt(1 - v[0] * v[0]);
                        results.add(new Embedding(v, results.size()));
                    }
                    return new EmbeddingResponse(results);
                }
            }, prompt -> {
                SELECTIONS.incrementAndGet();
                String text = prompt.getContents().contains("Sản phẩm 2:") ? "1,2" : "1";
                return new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
            });
        }
    }

    @Test @QuanTriFixture
    void catalogEvidenceAndCartRenderThroughChat() throws Exception {
        jdbc.sql("INSERT INTO danh_muc(ma_danh_muc,ten_danh_muc,duong_dan) VALUES (94001,'Làm sạch','fixture-cleanse')").update();
        jdbc.sql("INSERT INTO thuong_hieu(ma_thuong_hieu,ten_thuong_hieu,duong_dan) VALUES (94001,'Thương hiệu QA','fixture-brand')").update();
        themSanPham(94001, "Fresh Face Wash", "Đã ghi loại da", "Da dầu", 219000, 5);
        themSanPham(94002, "Daily Facial Cleanser", "Đã ghi loại da", "Da dầu, da nhạy cảm", 249000, 4);
        themSanPham(94003, "Unavailable Face Wash", "Đã ghi loại da", "Da dầu", 149000, 0);
        for(long product:List.of(94001L,94002L,94003L)) {
            com.beautyshop.integration.SyntheticKnowledge.approved(jdbc,product,"skin_types_vi","Da dầu");
            com.beautyshop.integration.SyntheticKnowledge.approved(jdbc,product,"skin_concerns_vi","da dễ nổi mụn");
        }
        tuVan.napLai();
        int indexCalls = EMBEDDINGS.get();
        assertThat(indexCalls).isPositive();
        tuVan.napLai();
        assertThat(EMBEDDINGS.get()).isEqualTo(indexCalls);

        jdbc.sql("UPDATE bien_the_san_pham SET gia_ban=225000,so_luong_tam_giu=2 WHERE ma_bien_the=94001").update();
        var response = mvc.perform(post("/chat").with(anonymous()).with(csrf()).param("cauHoi", QUESTION))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        boolean baseline = "before".equals(System.getenv("OPENAI04_CAPTURE"));
        assertThat(EMBEDDINGS.get()).isEqualTo(indexCalls + 1);
        if (baseline) {
            assertThat(response).contains("Chưa đủ thông tin").doesNotContain("Daily Facial Cleanser");
            assertThat(SELECTIONS.get()).isZero();
        } else {
            assertThat(response).contains("Daily Facial Cleanser", "Fresh Face Wash", "225.000", "QA-94002",
                "Loại da trong catalog", "Số lượng còn mua được: <strong>3</strong>", "Thêm vào giỏ",
                "/product-images/DEMO-006/main.png", "/products/qa-semantic-94002?variant=94002")
                .doesNotContain("Unavailable Face Wash", "Chưa đủ thông tin");
            assertThat(SELECTIONS.get()).isOne();
        }
        String capture = System.getenv("OPENAI04_CAPTURE");
        if (capture != null) {
            var browser = new ProcessBuilder("node", "docs/qa/OPENAI-04/browser.mjs", "http://127.0.0.1:" + port + "/chat", capture)
                .inheritIO().start();
            try {
                assertThat(browser.waitFor(65, TimeUnit.SECONDS)).isTrue();
                assertThat(browser.exitValue()).isZero();
            } finally { browser.destroy(); }
        }
    }

    private void themSanPham(long id, String ten, String moTa, String da, int gia, int ton) {
        jdbc.sql("""
            INSERT INTO san_pham(ma_san_pham,ma_danh_muc,ma_thuong_hieu,ten_san_pham,duong_dan,mo_ta,loai_da_phu_hop)
            VALUES (?,94001,94001,?,?,?,?)
            """).params(id, ten, "qa-semantic-" + id, moTa, da).update();
        jdbc.sql("""
            INSERT INTO bien_the_san_pham(ma_bien_the,ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho,url_hinh_anh)
            VALUES (?,?,?,'30 ml',?,?,'/product-images/DEMO-006/main.png')
            """).params(id, id, "QA-" + id, gia, ton).update();
    }
}
