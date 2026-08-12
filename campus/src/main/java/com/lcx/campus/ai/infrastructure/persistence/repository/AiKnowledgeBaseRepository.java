package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeBasePo;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AiKnowledgeBaseRepository {

    private final AiKnowledgeBaseMapper mapper;

    public AiKnowledgeBaseRepository(AiKnowledgeBaseMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<AiKnowledgeBasePo> findById(Long tenantId, Long knowledgeBaseId) {
        AiKnowledgeBasePo result = mapper.selectOne(new QueryWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId));
        return Optional.ofNullable(result);
    }

    public int insert(AiKnowledgeBasePo knowledgeBase) {
        return mapper.insert(knowledgeBase);
    }

    public int updateByTenantAndId(AiKnowledgeBasePo knowledgeBase) {
        return mapper.update(knowledgeBase, new UpdateWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", knowledgeBase.getTenantId())
                .eq("knowledge_base_id", knowledgeBase.getKnowledgeBaseId()));
    }

    public int deleteByTenantAndId(Long tenantId, Long knowledgeBaseId) {
        return mapper.delete(new QueryWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId));
    }
}
