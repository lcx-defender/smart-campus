package com.lcx.campus.ai.domain.model;

public record KnowledgeBase(Long knowledgeBaseId, Long tenantId, String name, String description,
                            Integer status, Integer isSchoolWide, Long createBy, Long updateBy) {
}
