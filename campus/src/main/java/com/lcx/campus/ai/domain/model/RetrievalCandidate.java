package com.lcx.campus.ai.domain.model;

public record RetrievalCandidate(
        String chunkId,
        Long knowledgeBaseId,
        Long documentId,
        Integer versionNo,
        String content,
        Integer pageNumber,
        String sectionPath,
        double score) {
    public RetrievalCandidate(String chunkId, Long documentId, Integer versionNo, String content,
                              Integer pageNumber, String sectionPath, double score) {
        this(chunkId, null, documentId, versionNo, content, pageNumber, sectionPath, score);
    }
}
