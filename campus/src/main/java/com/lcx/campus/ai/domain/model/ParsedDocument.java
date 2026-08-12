package com.lcx.campus.ai.domain.model;

import java.util.List;

public record ParsedDocument(List<ParsedSection> sections) {
    public ParsedDocument {
        sections = List.copyOf(sections);
    }
}
