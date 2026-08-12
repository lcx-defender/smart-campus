package com.lcx.campus.ai.domain.model;

public record KnowledgeDocumentVersionDetails(Long documentVersionId, Integer versionNo, Integer status,
                                              Integer stage, String originalFileName, String contentType,
                                              Long fileSize, Integer chunkCount, String errorCode,
                                              String errorMessage) {
}
