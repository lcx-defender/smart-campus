package com.lcx.campus.ai.domain.model;

import java.util.List;

public record AuthorizedSearchRequest(
        Long tenantId,
        Long userId,
        List<Long> knowledgeBaseIds,
        List<Long> roleIds,
        List<Long> deptIds,
        String query,
        int vectorTopK,
        int keywordTopK) {

    public AuthorizedSearchRequest {
        knowledgeBaseIds = List.copyOf(knowledgeBaseIds);
        roleIds = List.copyOf(roleIds);
        deptIds = List.copyOf(deptIds);
    }
}
