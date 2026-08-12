package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.KnowledgeBase;
import com.lcx.campus.ai.domain.model.KnowledgeBaseDetails;
import com.lcx.campus.ai.domain.model.KnowledgeBasePage;
import com.lcx.campus.ai.domain.model.KnowledgeBaseScope;

import java.util.Optional;

public interface KnowledgeBaseStorePort {
    Optional<KnowledgeBase> findById(Long tenantId, Long knowledgeBaseId);

    Optional<KnowledgeBaseDetails> findDetails(Long tenantId, Long knowledgeBaseId);

    KnowledgeBasePage page(Long tenantId, String name, Integer status, int pageNo, int pageSize);

    Long save(KnowledgeBase knowledgeBase, KnowledgeBaseScope scope);

    void update(KnowledgeBase knowledgeBase, KnowledgeBaseScope scope);

    void updateStatus(Long tenantId, Long knowledgeBaseId, Long updateBy, Integer status);

    void delete(Long tenantId, Long knowledgeBaseId);
}
