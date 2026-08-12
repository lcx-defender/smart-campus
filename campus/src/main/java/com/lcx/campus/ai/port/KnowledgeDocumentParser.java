package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.ParsedDocument;

public interface KnowledgeDocumentParser {
    boolean supports(String fileName);

    ParsedDocument parse(byte[] content, String fileName);
}
