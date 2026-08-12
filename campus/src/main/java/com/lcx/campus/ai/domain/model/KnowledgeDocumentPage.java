package com.lcx.campus.ai.domain.model;

import java.util.List;

public record KnowledgeDocumentPage(long total, long pages, List<KnowledgeDocumentDetails> list) {
    public KnowledgeDocumentPage {
        list = List.copyOf(list);
    }
}
