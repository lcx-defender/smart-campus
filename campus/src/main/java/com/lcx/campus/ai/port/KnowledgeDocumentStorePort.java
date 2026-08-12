package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.KnowledgeDocumentReservation;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentDeletion;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentDetails;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentPage;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentStoredVersion;
import com.lcx.campus.ai.domain.model.KnowledgeDocumentUploadResult;

public interface KnowledgeDocumentStorePort {
    boolean knowledgeBaseExists(Long tenantId, Long knowledgeBaseId);

    KnowledgeDocumentReservation reserve(Long tenantId, Long knowledgeBaseId, Long documentId,
                                         String documentName, Long userId);

    KnowledgeDocumentUploadResult completeUpload(KnowledgeDocumentStoredVersion version);

    void cancelReservation(Long tenantId, KnowledgeDocumentReservation reservation);

    KnowledgeDocumentPage page(Long tenantId, Long knowledgeBaseId, String name, Integer status,
                               int pageNo, int pageSize);

    KnowledgeDocumentDetails details(Long tenantId, Long knowledgeBaseId, Long documentId);

    void changeStatus(Long tenantId, Long knowledgeBaseId, Long documentId, Integer status, Long userId);

    void retry(Long tenantId, Long knowledgeBaseId, Long documentId, Long userId);

    KnowledgeDocumentDeletion markDeleting(Long tenantId, Long knowledgeBaseId, Long documentId, Long userId);

    void deleteFacts(Long tenantId, Long knowledgeBaseId, Long documentId);
}
