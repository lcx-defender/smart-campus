package com.lcx.campus.ai.domain.model;

public record KnowledgeDocumentStoredVersion(Long tenantId, Long knowledgeBaseId, Long documentId,
                                             Long documentVersionId, Integer versionNo, String objectKey,
                                             String originalFileName, String contentType, Long fileSize,
                                             String contentHash, Long createBy) {
}
