package com.lcx.campus.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "campus.ai")
public record AiProperties(
        @NotNull @Valid DeepSeek deepSeek,
        @NotNull @Valid Ollama ollama,
        @NotNull @Valid Retrieval retrieval,
        @NotNull @Valid Ingestion ingestion,
        @NotNull @Valid Memory memory) {

    public record DeepSeek(
            @NotBlank String baseUrl,
            @NotBlank String apiKey,
            @NotBlank String modelName,
            @NotNull Duration timeout) {
    }

    public record Ollama(
            @NotBlank String baseUrl,
            @NotBlank String embeddingModel) {
    }

    public record Retrieval(
            @Min(1) @Max(200) int vectorTopK,
            @Min(1) @Max(200) int keywordTopK,
            @Min(1) @Max(50) int finalTopK,
            @DecimalMin("0.0") @DecimalMax("1.0") double minEvidenceScore) {
    }

    public record Ingestion(
            @Min(1) @Max(50) int maxFileSizeMb,
            @Min(1) @Max(20) int maxAttempts,
            @NotNull Duration leaseDuration) {
    }

    public record Memory(
            @Min(1) @Max(100) int recentMessageCount,
            @NotNull Duration ttl) {
    }
}
