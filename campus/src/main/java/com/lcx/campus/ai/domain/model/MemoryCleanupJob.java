package com.lcx.campus.ai.domain.model;

public record MemoryCleanupJob(Long jobId, Long tenantId, Long userId, Long conversationId, Integer attemptCount) {
}
