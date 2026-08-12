package com.lcx.campus.ai.domain.model;

public record ParsedSection(String content, Integer pageNumber, String sectionPath,
                            Integer startOffset, Integer endOffset) {
}
