package com.lcx.campus.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class AiPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class)
            .withPropertyValues(
                    "campus.ai.deep-seek.base-url=https://api.deepseek.example/v1",
                    "campus.ai.deep-seek.api-key=test-key",
                    "campus.ai.deep-seek.model-name=deepseek-chat",
                    "campus.ai.deep-seek.timeout=30s",
                    "campus.ai.ollama.base-url=http://localhost:11434",
                    "campus.ai.ollama.embedding-model=qwen3-embedding:4b",
                    "campus.ai.retrieval.vector-top-k=30",
                    "campus.ai.retrieval.keyword-top-k=30",
                    "campus.ai.retrieval.final-top-k=8",
                    "campus.ai.retrieval.min-evidence-score=0.55",
                    "campus.ai.ingestion.max-file-size-mb=50",
                    "campus.ai.ingestion.max-attempts=5",
                    "campus.ai.ingestion.lease-duration=2m",
                    "campus.ai.memory.recent-message-count=20",
                    "campus.ai.memory.ttl=30m");

    @Test
    void validConfigurationIsBoundWithProductionDefaults() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            AiProperties properties = context.getBean(AiProperties.class);
            assertThat(properties.deepSeek().timeout()).isEqualTo(Duration.ofSeconds(30));
            assertThat(properties.ollama().embeddingModel()).isEqualTo("qwen3-embedding:4b");
            assertThat(properties.retrieval().finalTopK()).isEqualTo(8);
            assertThat(properties.ingestion().maxFileSizeMb()).isEqualTo(50);
            assertThat(properties.memory().ttl()).isEqualTo(Duration.ofMinutes(30));
        });
    }

    @Test
    void missingDeepSeekApiKeyPreventsStartup() {
        contextRunner.withPropertyValues("campus.ai.deep-seek.api-key=")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void invalidRetrievalLimitsPreventStartup() {
        contextRunner.withPropertyValues("campus.ai.retrieval.final-top-k=0")
                .run(context -> assertThat(context).hasFailed());
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(AiProperties.class)
    static class TestConfiguration {
    }
}
