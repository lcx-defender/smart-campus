package com.lcx.campus.ai.domain.model;

import java.util.List;

public record KnowledgeDocumentDetails(Long documentId, Long knowledgeBaseId, String name,
                                       Integer status, Integer activeVersionNo,
                                       List<KnowledgeDocumentVersionDetails> versions) {
    public KnowledgeDocumentDetails {
        versions = List.copyOf(versions);
    }
}
