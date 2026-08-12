package com.lcx.campus.ai.domain.model;

import java.util.List;

public record ConversationPage<T>(long total, long pages, List<T> items) {
    public ConversationPage { items = List.copyOf(items); }
}
