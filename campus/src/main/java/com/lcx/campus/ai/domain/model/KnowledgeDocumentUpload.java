package com.lcx.campus.ai.domain.model;

public record KnowledgeDocumentUpload(String originalFileName, String contentType, byte[] content) {
    public KnowledgeDocumentUpload {
        content = content.clone();
    }

    @Override
    public byte[] content() {
        return content.clone();
    }
}
