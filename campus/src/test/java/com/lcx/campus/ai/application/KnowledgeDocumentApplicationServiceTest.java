package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.KnowledgeDocumentStatus;
import com.lcx.campus.ai.domain.enums.KnowledgeIngestionStage;
import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUpload;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUploadResult;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentReservation;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.KnowledgeDocumentStorePort;
import com.lcx.campus.ai.port.KnowledgeFileStoragePort;
import com.lcx.campus.ai.port.KnowledgeIndexPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KnowledgeDocumentApplicationServiceTest {
    private KnowledgeDocumentStorePort store;
    private KnowledgeFileStoragePort storage;
    private KnowledgeDocumentApplicationService service;

    @BeforeEach
    void setUp() {
        store = mock(KnowledgeDocumentStorePort.class);
        storage = mock(KnowledgeFileStoragePort.class);
        CurrentAiUserPort user = mock(CurrentAiUserPort.class);
        when(user.get()).thenReturn(new AiUserContext(11L, 101L, 1001L, List.of(), List.of()));
        service = new KnowledgeDocumentApplicationService(store, storage, user,
                Optional.of(mock(KnowledgeIndexPort.class)));
        when(store.knowledgeBaseExists(11L, 5L)).thenReturn(true);
        when(store.reserve(any(), any(), any(), any(), any())).thenReturn(
                new KnowledgeDocumentReservation(20L, 30L, 1, true));
        when(storage.store(any(), any(), any(Long.class), any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(store.completeUpload(any())).thenAnswer(invocation -> {
            com.lcx.campus.ai.domain.model.KnowledgeDocumentStoredVersion value = invocation.getArgument(0);
            return new KnowledgeDocumentUploadResult(value.documentId(), value.documentVersionId(), value.versionNo(),
                    0, 0, 0, value.objectKey());
        });
    }

    @Test
    void acceptsSupportedExtensionAndMatchingMimeAndCreatesPendingJob() {
        KnowledgeDocumentUploadResult result = service.upload(5L, null,
                new KnowledgeDocumentUpload("handbook.pdf", "application/pdf", "%PDF".getBytes()));
        assertEquals(KnowledgeDocumentStatus.UPLOADED.getCode(), result.status());
        assertEquals(KnowledgeIngestionStage.NONE.getCode(), result.stage());
        assertEquals(0, result.jobStatus());
        verify(store).completeUpload(any());
    }

    @Test
    void rejectsExtensionMimeMismatchAndOversize() {
        assertThrows(IllegalArgumentException.class, () -> service.upload(5L, null,
                new KnowledgeDocumentUpload("fake.pdf", "text/plain", "text".getBytes())));
        assertThrows(IllegalArgumentException.class, () -> service.validate(
                "too-large.md", "text/markdown", 50L * 1024 * 1024 + 1));
    }

    @Test
    void objectKeyContainsTenantKnowledgeBaseDocumentAndVersion() {
        KnowledgeDocumentUploadResult result = service.upload(5L, null,
                new KnowledgeDocumentUpload("rules.md", "text/markdown", "# rules".getBytes()));
        assertEquals("knowledge/11/5/20/1/rules.md", result.objectKey());
    }
}
