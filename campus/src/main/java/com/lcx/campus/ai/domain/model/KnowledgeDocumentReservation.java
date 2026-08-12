package com.lcx.campus.ai.domain.model;

public record KnowledgeDocumentReservation(Long documentId, Long documentVersionId,
                                           Integer versionNo, boolean newDocument) {
}
