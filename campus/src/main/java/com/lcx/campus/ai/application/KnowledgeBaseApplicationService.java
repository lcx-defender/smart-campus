package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.KnowledgeBaseStatus;
import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.KnowledgeBase;
import com.lcx.campus.ai.domain.model.KnowledgeBaseDetails;
import com.lcx.campus.ai.domain.model.KnowledgeBasePage;
import com.lcx.campus.ai.domain.model.KnowledgeBaseScope;
import com.lcx.campus.ai.domain.service.KnowledgeAccessPolicy;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.KnowledgeBaseStorePort;
import com.lcx.campus.ai.port.KnowledgeScopeDirectoryPort;
import com.lcx.campus.exception.common.DataNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeBaseApplicationService {

    private final KnowledgeBaseStorePort store;
    private final CurrentAiUserPort currentUser;
    private final KnowledgeAccessPolicy accessPolicy;

    public KnowledgeBaseApplicationService(KnowledgeBaseStorePort store,
                                           KnowledgeScopeDirectoryPort directory,
                                           CurrentAiUserPort currentUser) {
        this.store = store;
        this.currentUser = currentUser;
        this.accessPolicy = new KnowledgeAccessPolicy(directory);
    }

    public KnowledgeBasePage page(String name, Integer status, Integer pageNo, Integer pageSize) {
        AiUserContext user = currentUser.get();
        if (status != null) {
            KnowledgeBaseStatus.fromCode(status);
        }
        int safePageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        return store.page(user.tenantId(), name, status, safePageNo, safePageSize);
    }

    public KnowledgeBaseDetails detail(Long knowledgeBaseId) {
        AiUserContext user = currentUser.get();
        return store.findDetails(user.tenantId(), knowledgeBaseId)
                .orElseThrow(() -> new DataNotFoundException("知识库不存在"));
    }

    public Long create(String name, String description, Integer isSchoolWide,
                       List<Long> roleIds, List<Long> departmentIds) {
        AiUserContext user = currentUser.get();
        KnowledgeBaseScope scope = accessPolicy.validate(user.tenantId(), isSchoolWide, roleIds, departmentIds);
        KnowledgeBase value = new KnowledgeBase(null, user.tenantId(), name, description,
                KnowledgeBaseStatus.ACTIVE.getCode(), isSchoolWide, user.userId(), user.userId());
        return store.save(value, scope);
    }

    public void update(Long knowledgeBaseId, String name, String description, Integer isSchoolWide,
                       List<Long> roleIds, List<Long> departmentIds) {
        AiUserContext user = currentUser.get();
        KnowledgeBase existing = requireExisting(user.tenantId(), knowledgeBaseId);
        KnowledgeBaseScope scope = accessPolicy.validate(user.tenantId(), isSchoolWide, roleIds, departmentIds);
        store.update(new KnowledgeBase(existing.knowledgeBaseId(), user.tenantId(), name, description,
                existing.status(), isSchoolWide, existing.createBy(), user.userId()), scope);
    }

    public void changeStatus(Long knowledgeBaseId, Integer status) {
        AiUserContext user = currentUser.get();
        KnowledgeBaseStatus target = KnowledgeBaseStatus.fromCode(status);
        if (target == KnowledgeBaseStatus.DELETING) {
            throw new IllegalArgumentException("删除中状态仅允许由后端删除流程设置");
        }
        requireExisting(user.tenantId(), knowledgeBaseId);
        store.updateStatus(user.tenantId(), knowledgeBaseId, user.userId(), target.getCode());
    }

    public void delete(Long knowledgeBaseId) {
        AiUserContext user = currentUser.get();
        requireExisting(user.tenantId(), knowledgeBaseId);
        store.delete(user.tenantId(), knowledgeBaseId);
    }

    private KnowledgeBase requireExisting(Long tenantId, Long knowledgeBaseId) {
        return store.findById(tenantId, knowledgeBaseId)
                .orElseThrow(() -> new DataNotFoundException("知识库不存在"));
    }
}
