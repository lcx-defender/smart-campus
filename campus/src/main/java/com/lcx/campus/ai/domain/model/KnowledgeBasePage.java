package com.lcx.campus.ai.domain.model;

import java.util.List;

public record KnowledgeBasePage(long total, long pages, List<KnowledgeBase> list) {
    public KnowledgeBasePage {
        list = List.copyOf(list);
    }
}
