package com.beautyshop.ai;

import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class OpenAiRagTest {
    @Test void configurationHonorsSwitchAndKey() {
        var context = new org.springframework.boot.test.context.runner.ApplicationContextRunner()
            .withUserConfiguration(OpenAiRag_Config.class)
            .withPropertyValues("app.ai.provider=openai", "app.ai.openai.model=gpt-6-luna",
                "app.ai.openai.embedding-model=text-embedding-3-small");
        context.withPropertyValues("app.ai.enabled=false", "app.ai.openai.api-key=fixture")
            .run(c -> assertThat(c.getBeanProvider(RagProvider.class).getIfAvailable()).isNull());
        context.withPropertyValues("app.ai.enabled=true", "app.ai.openai.api-key=")
            .run(c -> assertThat(c.getBeanProvider(RagProvider.class).getIfAvailable()).isNull());
        context.withPropertyValues("app.ai.enabled=true", "app.ai.openai.api-key=fixture")
            .run(c -> assertThat(c.getBeanProvider(RagProvider.class).getIfAvailable()).isNotNull());
    }

    @Test void responsesAndEmbeddingUseLoopbackOnly() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        var response = new AtomicReference<>("{\"status\":\"completed\",\"output\":[{\"type\":\"reasoning\",\"encrypted_content\":\"hidden\"},{\"type\":\"message\",\"role\":\"assistant\",\"content\":[{\"type\":\"output_text\",\"text\":\"Chào \"},{\"type\":\"output_text\",\"text\":\"bạn\"}]}]}");
        var embeddingModel = new AtomicReference<>("text-embedding-3-small");
        var dimensions = new java.util.concurrent.atomic.AtomicInteger(1536);
        var status = new java.util.concurrent.atomic.AtomicInteger(200);
        var delay = new java.util.concurrent.atomic.AtomicBoolean(false);
        server.createContext("/v1/responses", exchange -> {
            if (delay.get()) try {Thread.sleep(1500);} catch (InterruptedException ignored) {Thread.currentThread().interrupt();}
            byte[] bytes = response.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type","application/json");
            exchange.sendResponseHeaders(status.get(),bytes.length);
            try (var out = exchange.getResponseBody()) {out.write(bytes);}
        });
        server.createContext("/v1/embeddings", exchange -> {
            String values = "0.1,".repeat(dimensions.get()-1) + "0.1";
            var data = ("{\"model\":\""+embeddingModel.get()+"\",\"data\":[{\"index\":0,\"embedding\":["+values+"]}],\"usage\":{\"total_tokens\":2}}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type","application/json");
            exchange.sendResponseHeaders(200,data.length);
            try (var out = exchange.getResponseBody()) {out.write(data);}
        });
        server.start();
        try {
            var client = OpenAIOkHttpClient.builder().apiKey("fixture").baseUrl("http://127.0.0.1:"+server.getAddress().getPort()+"/v1")
                .maxRetries(0).timeout(Duration.ofMillis(900)).build();
            var ai = OpenAiRag_Config.provider(client,"gpt-6-luna","text-embedding-3-small",800);
            assertThat(ai.chat().call("fixture")).isEqualTo("Chào bạn");
            assertThat(ai.embedding().embed("fixture")).hasSize(1536);
            var completed = response.get();
            for (String state : new String[]{"failed","incomplete"}) {
                response.set(completed.replace("completed", state));
                assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(IllegalStateException.class);
            }
            embeddingModel.set("other");
            assertThatThrownBy(() -> ai.embedding().embed("fixture")).isInstanceOf(IllegalStateException.class);
            embeddingModel.set("text-embedding-3-small");
            dimensions.set(4);
            assertThatThrownBy(() -> ai.embedding().embed("fixture")).isInstanceOf(IllegalStateException.class);
            response.set("{}");
            assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(RuntimeException.class);
            for (int code : new int[]{400,401,403,429,500}) {
                status.set(code);
                assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(RuntimeException.class);
            }
            status.set(200);
            delay.set(true);
            assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(RuntimeException.class);
        } finally {server.stop(0);}
    }
}
