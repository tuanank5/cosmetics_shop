package com.beautyshop.ai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.embeddings.EmbeddingCreateParams;
import com.openai.models.responses.ResponseCreateParams;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.LongAdder;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
class OpenAiRag_Config {
    @Bean
    @ConditionalOnProperty(name = "app.ai.provider", havingValue = "openai")
    RagProvider openAi(@Value("${app.ai.openai.api-key:}") String key,
                       @Value("${app.ai.openai.model}") String model,
                       @Value("${app.ai.openai.embedding-model}") String embeddingModel) {
        if (key.isBlank()) return null;
        var client = OpenAIOkHttpClient.builder().apiKey(key).timeout(Duration.ofSeconds(8)).maxRetries(0).build();
        return provider(client, model, embeddingModel);
    }

    static RagProvider provider(OpenAIClient client, String model, String embeddingModel) {
        var budget = new Budget();
        EmbeddingModel embeddings = new EmbeddingModel() {
            @Override public float[] embed(Document doc) { return embed(doc.getText()); }
            @Override public int dimensions() { return 1536; }
            @Override public EmbeddingResponse call(EmbeddingRequest request) {
                budget.acquire();
                var result = client.embeddings().create(EmbeddingCreateParams.builder().model(embeddingModel)
                    .dimensions(1536).inputOfArrayOfStrings(request.getInstructions()).build());
                budget.tokens.add(result.usage().totalTokens());
                var rows = new ArrayList<Embedding>();
                for (var item : result.data()) {
                    var values = item.embedding();
                    if (values.size() != 1536 || item.index() != rows.size()) throw new IllegalStateException("Embedding không hợp lệ.");
                    var vector = new float[1536];
                    for (int i = 0; i < vector.length; i++) {
                        vector[i] = values.get(i);
                        if (!Float.isFinite(vector[i])) throw new IllegalStateException("Embedding không hợp lệ.");
                    }
                    rows.add(new Embedding(vector, rows.size()));
                }
                if (rows.size() != request.getInstructions().size()) throw new IllegalStateException("Thiếu embedding.");
                return new EmbeddingResponse(rows);
            }
        };
        return new RagProvider(embeddings, prompt -> {
            budget.acquire();
            var result = client.responses().create(ResponseCreateParams.builder().model(model)
                .input(prompt.getContents()).maxOutputTokens(128).store(false).build());
            result.usage().ifPresent(usage -> budget.tokens.add(usage.totalTokens()));
            String answer = result.output().stream().flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream()).flatMap(content -> content.outputText().stream())
                .map(text -> text.text()).findFirst().orElseThrow();
            return new ChatResponse(List.of(new Generation(new AssistantMessage(answer))));
        });
    }

    private static final class Budget {
        final LongAdder tokens = new LongAdder();
        long batDau = System.nanoTime();
        int soYeuCau;
        synchronized void acquire() {
            if (System.nanoTime() - batDau >= Duration.ofMinutes(1).toNanos()) {
                batDau = System.nanoTime();
                soYeuCau = 0;
                org.slf4j.LoggerFactory.getLogger(OpenAiRag_Config.class).info("OpenAI usage tokens={}", tokens.sumThenReset());
            }
            if (++soYeuCau > 60) throw new IllegalStateException("Đã đạt giới hạn yêu cầu tư vấn.");
        }
    }
}