package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.IngestionFailureDecision;
import com.lcx.campus.ai.domain.model.IngestionJob;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public interface IngestionJobStorePort {
    Optional<IngestionJob> claim(String owner, Instant now, Duration leaseDuration);

    boolean renew(Long jobId, String owner, Instant now, Duration leaseDuration);

    void succeed(Long jobId, String owner);

    void fail(Long jobId, String owner, IngestionFailureDecision decision,
              String errorCode, String safeErrorMessage, boolean ocrRequired);
}
