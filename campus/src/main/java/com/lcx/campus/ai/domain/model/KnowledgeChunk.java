package com.lcx.campus.ai.domain.model;

public record KnowledgeChunk(String chunkId, Integer ordinal, String content, Integer pageNumber,
                             String sectionPath, Integer startOffset, Integer endOffset) {
}
