package com.lcx.campus.ai.api;

import com.lcx.campus.ai.api.dto.document.KnowledgeDocumentView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KnowledgeDocumentControllerTest {
    @Test
    void responseEnumFacingFieldsAreInteger() throws Exception {
        assertEquals(Integer.class, KnowledgeDocumentView.class.getDeclaredField("status").getType());
        assertEquals(Integer.class, KnowledgeDocumentView.class.getDeclaredField("stage").getType());
        assertEquals(Integer.class, KnowledgeDocumentView.class.getDeclaredField("jobStatus").getType());
    }
}
