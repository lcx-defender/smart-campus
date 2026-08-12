package com.lcx.campus.ai.domain.model;

public record IngestionJob(Long ingestionJobId, Long tenantId, Long knowledgeBaseId,
                           Long documentId, Long documentVersionId, Integer versionNo,
                           String contentHash, Integer jobGeneration, Integer attemptCount) {
}
