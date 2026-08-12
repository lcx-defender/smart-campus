package com.lcx.campus.config;

import com.lcx.campus.ai.infrastructure.llm.OllamaEmbeddingAdapter;
import com.lcx.campus.ai.port.EmbeddingPort;
import com.lcx.campus.ai.port.ChatModelPort;
import com.lcx.campus.ai.infrastructure.llm.DeepSeekChatModelAdapter;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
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

    @Bean
    public StreamingChatModel deepSeekStreamingChatModel(AiProperties properties) {
        return OpenAiStreamingChatModel.builder()
                .baseUrl(properties.deepSeek().baseUrl())
                .apiKey(properties.deepSeek().apiKey())
                .modelName(properties.deepSeek().modelName())
                .timeout(properties.deepSeek().timeout())
                .logRequests(false).logResponses(false).build();
    }

    @Bean
    public ChatModelPort chatModelPort(StreamingChatModel deepSeekStreamingChatModel) {
        return new DeepSeekChatModelAdapter(deepSeekStreamingChatModel);
    }
}
