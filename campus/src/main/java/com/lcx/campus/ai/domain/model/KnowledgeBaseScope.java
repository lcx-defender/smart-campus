package com.lcx.campus.ai.domain.model;

import java.util.List;

public record KnowledgeBaseScope(List<Long> roleIds, List<Long> departmentIds) {
    public KnowledgeBaseScope {
        roleIds = roleIds == null ? List.of() : List.copyOf(roleIds);
        departmentIds = departmentIds == null ? List.of() : List.copyOf(departmentIds);
    }
}
