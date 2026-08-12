package com.lcx.campus.ai.domain.model;

import java.util.List;

public record AiUserContext(Long tenantId, Long userId, Long identityId,
                            List<Long> roleIds, List<Long> departmentIds) {
    public AiUserContext {
        roleIds = roleIds == null ? List.of() : List.copyOf(roleIds);
        departmentIds = departmentIds == null ? List.of() : List.copyOf(departmentIds);
    }
}
