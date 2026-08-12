package com.lcx.campus.ai.domain.model;

public record KnowledgeDocumentUploadResult(Long documentId, Long documentVersionId, Integer versionNo,
                                            Integer status, Integer stage, Integer jobStatus, String objectKey) {
}
