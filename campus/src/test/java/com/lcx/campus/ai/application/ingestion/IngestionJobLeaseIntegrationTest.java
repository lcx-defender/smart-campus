package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.enums.KnowledgeJobStatus;
import com.lcx.campus.ai.domain.model.IngestionFailureDecision;
import com.lcx.campus.ai.domain.service.IngestionStateMachine;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class IngestionJobLeaseIntegrationTest {
    private final IngestionStateMachine machine = new IngestionStateMachine(3, Duration.ofSeconds(10));

    @Test
    void retryUsesExponentialBackoffThenDeadLettersAtLimit() {
        Instant now = Instant.parse("2026-08-13T00:00:00Z");
        IngestionFailureDecision retry = machine.failure(1, true, now);
        assertEquals(KnowledgeJobStatus.PENDING.getCode(), retry.status());
        assertEquals(now.plusSeconds(20), retry.nextRunAt());

        IngestionFailureDecision dead = machine.failure(3, true, now);
        assertEquals(KnowledgeJobStatus.DEAD_LETTER.getCode(), dead.status());
        assertFalse(dead.retryable());
    }

    @Test
    void permanentFailureNeverRetries() {
        IngestionFailureDecision decision = machine.failure(1, false, Instant.EPOCH);
        assertEquals(KnowledgeJobStatus.FAILED.getCode(), decision.status());
        assertFalse(decision.retryable());
    }
}
