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
    @Test void responsesAndEmbeddingUseLoopbackOnly() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        var response = new AtomicReference<>("{\"output\":[{\"type\":\"message\",\"role\":\"assistant\",\"content\":[{\"type\":\"output_text\",\"text\":\"1\"}]}]}");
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
            String values = "0.1,".repeat(1535) + "0.1";
            var data = ("{\"data\":[{\"index\":0,\"embedding\":["+values+"]}],\"usage\":{\"total_tokens\":2}}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type","application/json");
            exchange.sendResponseHeaders(200,data.length);
            try (var out = exchange.getResponseBody()) {out.write(data);}
        });
        server.start();
        try {
            var client = OpenAIOkHttpClient.builder().apiKey("fixture").baseUrl("http://127.0.0.1:"+server.getAddress().getPort()+"/v1")
                .maxRetries(0).timeout(Duration.ofMillis(900)).build();
            var ai = OpenAiRag_Config.provider(client,"gpt-6-luna","text-embedding-3-small");
            assertThat(ai.chat().call("fixture")).isEqualTo("1");
            assertThat(ai.embedding().embed("fixture")).hasSize(1536);
            response.set("{}");
            assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(RuntimeException.class);
            for (int code : new int[]{401,429}) {
                status.set(code);
                assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(RuntimeException.class);
            }
            delay.set(true);
            assertThatThrownBy(() -> ai.chat().call("fixture")).isInstanceOf(RuntimeException.class);
        } finally {server.stop(0);}
    }
}
