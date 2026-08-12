package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.enums.IngestionErrorType;
import com.lcx.campus.ai.domain.model.IngestionFailureDecision;
import com.lcx.campus.ai.domain.model.IngestionJob;
import com.lcx.campus.ai.domain.service.IngestionStateMachine;
import com.lcx.campus.ai.port.IngestionJobStorePort;
import com.lcx.campus.ai.port.IngestionPipelinePort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public class IngestionJobWorker {
    private final IngestionJobStorePort store;
    private final IngestionPipelinePort pipeline;
    private final IngestionStateMachine stateMachine;
    private final String owner;
    private final Duration leaseDuration;
    private final Clock clock;

    public IngestionJobWorker(IngestionJobStorePort store, IngestionPipelinePort pipeline,
                              IngestionStateMachine stateMachine, String owner,
                              Duration leaseDuration, Clock clock) {
        this.store = store;
        this.pipeline = pipeline;
        this.stateMachine = stateMachine;
        this.owner = owner;
        this.leaseDuration = leaseDuration;
        this.clock = clock;
    }

    public boolean runOne() {
        Optional<IngestionJob> claimed = store.claim(owner, clock.instant(), leaseDuration);
        if (claimed.isEmpty()) {
            return false;
        }
        IngestionJob job = claimed.get();
        try {
            pipeline.process(job, owner);
            store.succeed(job.ingestionJobId(), owner);
        } catch (IngestionException exception) {
            boolean retryable = exception.getErrorType() == IngestionErrorType.RETRYABLE;
            boolean ocrRequired = exception.getErrorType() == IngestionErrorType.OCR_REQUIRED;
            IngestionFailureDecision decision = stateMachine.failure(job.attemptCount(), retryable, clock.instant());
            store.fail(job.ingestionJobId(), owner, decision, exception.getErrorCode(),
                    safeMessage(exception), ocrRequired);
        } catch (RuntimeException exception) {
            IngestionFailureDecision decision = stateMachine.failure(job.attemptCount(), true, clock.instant());
            store.fail(job.ingestionJobId(), owner, decision, "UNEXPECTED_ERROR", safeMessage(exception), false);
        }
        return true;
    }

    private String safeMessage(RuntimeException exception) {
        String message = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
        return message.substring(0, Math.min(message.length(), 500));
    }
}
