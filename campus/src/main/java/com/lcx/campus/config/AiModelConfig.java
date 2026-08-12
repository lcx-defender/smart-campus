package com.lcx.campus.config;

import com.lcx.campus.ai.infrastructure.llm.OllamaEmbeddingAdapter;
import com.lcx.campus.ai.port.EmbeddingPort;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class AiModelConfig {
    @Bean
    public EmbeddingModel ollamaEmbeddingModel(AiProperties properties) {
        return OllamaEmbeddingModel.builder()
                .baseUrl(properties.ollama().baseUrl())
                .modelName(properties.ollama().embeddingModel())
                .timeout(Duration.ofSeconds(60))
                .maxRetries(2)
                .build();
    }

    @Bean
    public EmbeddingPort embeddingPort(EmbeddingModel ollamaEmbeddingModel) {
        return new OllamaEmbeddingAdapter(ollamaEmbeddingModel, 32);
    }
}
