package com.lcx.campus.ai.domain.model;

public record RetrievalCandidate(
        String chunkId,
        Long documentId,
        Integer versionNo,
        String content,
        Integer pageNumber,
        String sectionPath,
        double score) {
}
