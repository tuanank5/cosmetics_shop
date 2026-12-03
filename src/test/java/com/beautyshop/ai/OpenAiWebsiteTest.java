package com.beautyshop.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import com.beautyshop.integration.QuanTriFixture;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={"app.ai.enabled=true","app.ai.provider=openai","app.ai.openai.api-key="})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named="QA_OPENAI_WEBSITE", matches="true")
class OpenAiWebsiteTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final AtomicInteger batches = new AtomicInteger();
    private static final AtomicInteger chats = new AtomicInteger();
    @Autowired MockMvc mvc;
    @Autowired org.springframework.jdbc.core.simple.JdbcClient jdbc;
    private static final java.util.concurrent.atomic.AtomicBoolean quota = new java.util.concurrent.atomic.AtomicBoolean();
    @org.springframework.boot.test.web.server.LocalServerPort int port;

    @TestConfiguration
    static class Loopback {
        @Bean(destroyMethod="stopNow")
        Fixture fixture() throws Exception { return new Fixture(); }

        @Bean
        @org.springframework.context.annotation.Primary
        RagProvider fixtureProvider(Fixture fixture) {
            var client = OpenAIOkHttpClient.builder().apiKey("fixture-website-private").maxRetries(0)
                .baseUrl("http://127.0.0.1:" + fixture.server.getAddress().getPort() + "/v1").build();
            return OpenAiRag_Config.provider(client, "gpt-6-luna", "text-embedding-3-small", 800);
        }
    }

    static class Fixture {
        final HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        Fixture() throws Exception {
            server.createContext("/v1", exchange -> {
                try (exchange) {
                    var body = JSON.readTree(exchange.getRequestBody());
                    Object response;
                    if (exchange.getRequestURI().getPath().equals("/v1/embeddings")) {
                        var rows = new ArrayList<Object>();
                        for (var input : body.get("input")) {
                            var vector = new float[1536];
                            String text = input.asText();
                            int axis = text.contains("Đổi trả") ? 0 : text.contains("da khô") ? 2
                                : text.contains("thiên văn") ? 3 : 1;
                            vector[axis] = 1;
                            rows.add(Map.of("index", rows.size(), "embedding", vector));
                        }
                        batches.incrementAndGet();
                        response = Map.of("data", rows, "model", "text-embedding-3-small", "usage", Map.of("total_tokens", 5));
                    } else {
                        if (!body.path("model").asText().equals("gpt-6-luna") || body.path("store").asBoolean(true)
                                || body.path("max_output_tokens").asInt() != 800 || body.has("temperature")) {
                            exchange.sendResponseHeaders(400, -1);
                            return;
                        }
                        chats.incrementAndGet();
                        if (quota.get()) {
                            exchange.sendResponseHeaders(429, -1);
                            return;
                        }
                        response = Map.of("status","completed","output",List.of(Map.of("type","message","role","assistant",
                            "content",List.of(Map.of("type","output_text","text","1")))));
                    }
                    byte[] bytes = JSON.writeValueAsBytes(response);
                    exchange.getResponseHeaders().set("Content-Type","application/json");
                    exchange.sendResponseHeaders(200,bytes.length);
                    exchange.getResponseBody().write(bytes);
                }
            });
            server.start();
        }
        public void stopNow() { server.stop(0); }
    }

    @Test @QuanTriFixture
    void reindexAndAnswerThroughWebsite() throws Exception {
        long category = jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES ('QA 02','qa-openai02') RETURNING ma_danh_muc").query(Long.class).single();
        long brand = jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES ('QA 02','qa-openai02') RETURNING ma_thuong_hieu").query(Long.class).single();
        long product = jdbc.sql("""
            INSERT INTO san_pham(ma_danh_muc,ma_thuong_hieu,ten_san_pham,duong_dan,loai_da_phu_hop)
            VALUES (?,?,'Serum QA','serum-qa-openai02','da khô') RETURNING ma_san_pham
            """).params(category,brand).query(Long.class).single();
        long variant = jdbc.sql("""
            INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho)
            VALUES (?,'QA-OPENAI02','30 ml',155000,7) RETURNING ma_bien_the
            """).param(product).query(Long.class).single();
        com.beautyshop.integration.SyntheticKnowledge.approved(jdbc,product,"skin_types_vi","da khô");
        try {
            verifyWebsite(variant);
        } finally {
            quota.set(false);
            jdbc.sql("DELETE FROM kien_thuc_san_pham WHERE ma_san_pham=?").param(product).update();
            jdbc.sql("DELETE FROM bien_the_san_pham WHERE ma_bien_the=?").param(variant).update();
            jdbc.sql("DELETE FROM san_pham WHERE ma_san_pham=?").param(product).update();
            jdbc.sql("DELETE FROM thuong_hieu WHERE ma_thuong_hieu=?").param(brand).update();
            jdbc.sql("DELETE FROM danh_muc WHERE ma_danh_muc=?").param(category).update();
        }
    }

    private void verifyWebsite(long variant) throws Exception {
        int initialChats = chats.get();
        int initialBatches = batches.get();
        assertThat(jdbc.sql("SELECT COUNT(*) FROM chi_muc_tu_van_json").query(Integer.class).single()).isZero();
        mvc.perform(post("/chat").with(csrf()).param("cauHoi", "Đổi trả trong bao lâu?"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Tư vấn AI từ thông tin cửa hàng đã kiểm tra")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("/account/returns")));
        assertThat(chats.get()).isEqualTo(initialChats + 1);
        assertThat(batches.get()).isEqualTo(initialBatches);
        assertThat(jdbc.sql("SELECT COUNT(*) FROM chi_muc_tu_van_json").query(Integer.class).single()).isZero();
        mvc.perform(post("/admin/ai/reindex").with(csrf())).andExpect(flash().attributeExists("message"));
        int first = batches.get();
        mvc.perform(post("/admin/ai/reindex").with(csrf())).andExpect(flash().attributeExists("message"));
        assertThat(batches.get()).isEqualTo(first);
        var uri = java.net.URI.create("http://127.0.0.1:" + port + "/chat");
        var cookies = new java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ALL);
        try (var browser = java.net.http.HttpClient.newBuilder().cookieHandler(cookies).build()) {
            var page = browser.send(java.net.http.HttpRequest.newBuilder(uri).GET().build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
            var token = java.util.regex.Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)").matcher(page.body());
            assertThat(page.statusCode()).isEqualTo(200);
            assertThat(token.find()).isTrue();
            String csrf = token.group(1);
            String faq = ask(browser, uri, csrf, "Đổi trả trong bao lâu?");
            assertThat(faq).doesNotContain("fixture-website-private").contains("7 ngày", "/account/returns",
                "Tư vấn AI từ thông tin cửa hàng đã kiểm tra");

            jdbc.sql("UPDATE bien_the_san_pham SET gia_ban=175000,so_luong_tam_giu=4 WHERE ma_bien_the=?")
                .param(variant).update();
            String source = "/products/serum-qa-openai02?variant=" + variant;
            String card = ask(browser, uri, csrf, "Tôi cần sản phẩm cho da khô");
            assertThat(card).contains(source, "QA-OPENAI02", "175.000", "Số lượng còn mua được: <strong>3</strong>");
            var detail = browser.send(java.net.http.HttpRequest.newBuilder(uri.resolve(source)).GET().build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
            assertThat(detail.statusCode()).isEqualTo(200);
            assertThat(detail.body()).contains("QA-OPENAI02");

            String missing = ask(browser, uri, csrf, "Hỏi về thiên văn");
            assertThat(missing).contains("Chưa đủ thông tin").doesNotContain(source, "QA-OPENAI02");
            assertThat(chats.get()).isEqualTo(initialChats + 3);
            quota.set(true);
            String fallback = ask(browser, uri, csrf, "Đổi trả trong bao lâu?");
            assertThat(fallback).contains("AI hiện chưa sẵn sàng", "7 ngày", "/account/returns");
        }
        assertThat(chats.get()).isEqualTo(initialChats + 4);
        assertThat(batches.get()).isEqualTo(first + 4);
        if("BEAUTYSHOP-FINAL-ACCEPTANCE-01".equals(System.getenv("MASTER_QA_TASK"))) {
            java.nio.file.Files.writeString(java.nio.file.Path.of("docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/openai-http-mock-calls.json"),
                "{\"embedding_batches\":"+batches.get()+",\"responses\":"+chats.get()+",\"live_calls\":0,\"scope\":\"OpenAiWebsiteTest loopback HTTP fixture\"}");
        }
    }

    private String ask(java.net.http.HttpClient browser, java.net.URI uri, String csrf, String question) throws Exception {
        String form = "_csrf=" + csrf + "&cauHoi=" + java.net.URLEncoder.encode(question, java.nio.charset.StandardCharsets.UTF_8);
        var answer = browser.send(java.net.http.HttpRequest.newBuilder(uri)
            .header("Content-Type","application/x-www-form-urlencoded;charset=UTF-8")
            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(form)).build(),
            java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(answer.statusCode()).isEqualTo(200);
        return answer.body();
    }
}
