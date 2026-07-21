package com.programacion.taller3.config;

import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatMemoryVectorStoreConfig {

    @Bean
    public QdrantVectorStore chatMemoryVectorStore(QdrantClient qdrantClient, EmbeddingModel embeddingModel) {
        return QdrantVectorStore.builder(qdrantClient, embeddingModel)
                .collectionName("chat_memory")
                .initializeSchema(true)
                .build();
    }
    @Bean
    public VectorStoreChatMemoryAdvisor chatMemoryAdvisor(
            @Qualifier("chatMemoryVectorStore") QdrantVectorStore chatMemoryVectorStore) {
        VectorStore limpio = new SanitizingVectorStore(chatMemoryVectorStore);
        return VectorStoreChatMemoryAdvisor.builder(limpio)
                .defaultTopK(5)
                .build();
    }
}