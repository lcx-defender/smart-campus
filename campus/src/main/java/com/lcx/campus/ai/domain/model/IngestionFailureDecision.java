package com.lcx.campus.ai.domain.model;

import java.time.Instant;

public record IngestionFailureDecision(Integer status, boolean retryable, Instant nextRunAt) {
}
