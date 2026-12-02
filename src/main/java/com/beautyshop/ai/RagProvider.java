package com.beautyshop.ai;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;

public record RagProvider(EmbeddingModel embedding, ChatModel chat, ShoppingAdvisor advisor) {
    public RagProvider(EmbeddingModel embedding, ChatModel chat) { this(embedding, chat, null); }
}
