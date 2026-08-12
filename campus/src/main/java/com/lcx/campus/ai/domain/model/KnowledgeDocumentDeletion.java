package com.lcx.campus.ai.domain.model;

import java.util.List;

public record KnowledgeDocumentDeletion(Long tenantId, Long knowledgeBaseId, Long documentId,
                                        List<KnowledgeDocumentObject> objects) {
    public KnowledgeDocumentDeletion {
        objects = List.copyOf(objects);
    }
}
