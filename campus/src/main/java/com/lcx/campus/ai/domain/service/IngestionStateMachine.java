package com.lcx.campus.ai.domain.service;

import com.lcx.campus.ai.domain.enums.KnowledgeJobStatus;
import com.lcx.campus.ai.domain.model.IngestionFailureDecision;

import java.time.Duration;
import java.time.Instant;

public class IngestionStateMachine {
    private final int maxAttempts;
    private final Duration baseBackoff;

    public IngestionStateMachine(int maxAttempts, Duration baseBackoff) {
        if (maxAttempts < 1 || baseBackoff.isNegative() || baseBackoff.isZero()) {
            throw new IllegalArgumentException("摄取重试参数无效");
        }
        this.maxAttempts = maxAttempts;
        this.baseBackoff = baseBackoff;
    }

    public IngestionFailureDecision failure(int attemptCount, boolean retryable, Instant now) {
        if (!retryable) {
            return new IngestionFailureDecision(KnowledgeJobStatus.FAILED.getCode(), false, now);
        }
        if (attemptCount >= maxAttempts) {
            return new IngestionFailureDecision(KnowledgeJobStatus.DEAD_LETTER.getCode(), false, now);
        }
        long multiplier = 1L << Math.min(attemptCount, 20);
        return new IngestionFailureDecision(KnowledgeJobStatus.PENDING.getCode(), true,
                now.plus(baseBackoff.multipliedBy(multiplier)));
    }
}
