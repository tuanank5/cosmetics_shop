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
                            vector[input.asText().contains("Đổi trả") ? 0 : 1] = 1;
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
            String form = "_csrf=" + token.group(1) + "&cauHoi=" + java.net.URLEncoder.encode(
                "Đổi trả trong bao lâu?", java.nio.charset.StandardCharsets.UTF_8);
            var answer = browser.send(java.net.http.HttpRequest.newBuilder(uri)
                .header("Content-Type","application/x-www-form-urlencoded;charset=UTF-8")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(form)).build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
            assertThat(answer.statusCode()).isEqualTo(200);
            assertThat(answer.body()).doesNotContain("fixture-website-private").contains("7 ngày", "/account/returns", "Tư vấn AI từ thông tin cửa hàng đã kiểm tra");
        }
        assertThat(chats.get()).isEqualTo(1);
        assertThat(batches.get()).isEqualTo(first + 1);
    }
}
