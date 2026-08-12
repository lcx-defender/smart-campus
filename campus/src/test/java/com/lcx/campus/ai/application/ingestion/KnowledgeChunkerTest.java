package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.model.ParsedDocument;
import com.lcx.campus.ai.domain.model.ParsedSection;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeChunkerTest {
    @Test
    void sameInputProducesStableIdsAndLongSectionsUseOverlap() {
        String content = "A".repeat(1200);
        ParsedDocument document = new ParsedDocument(List.of(new ParsedSection(content, 3, "第一章", 10, 1210)));
        KnowledgeChunker chunker = new KnowledgeChunker(500, 100);

        var first = chunker.chunk(11L, 20L, 2, document);
        var second = chunker.chunk(11L, 20L, 2, document);

        assertEquals(first, second);
        assertTrue(first.size() > 2);
        assertEquals(3, first.get(0).pageNumber());
        assertEquals("第一章", first.get(0).sectionPath());
        assertEquals(first.get(0).endOffset() - 100, first.get(1).startOffset());
    }
}
