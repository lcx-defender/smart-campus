package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.MemoryCleanupJob;

import java.util.Optional;

public interface MemoryCleanupPort {
    void enqueue(Long tenantId, Long userId, Long conversationId);
    Optional<MemoryCleanupJob> claimDue();
    void complete(Long jobId);
    void retry(Long jobId, Integer attemptCount, String errorMessage);
}
