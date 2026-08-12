package com.lcx.campus.ai.domain.service;

import com.lcx.campus.ai.domain.enums.BinaryFlag;
import com.lcx.campus.ai.domain.model.KnowledgeBaseScope;
import com.lcx.campus.ai.port.KnowledgeScopeDirectoryPort;
import com.lcx.campus.exception.common.ForbiddenOperationException;

import java.util.List;

public class KnowledgeAccessPolicy {

    private final KnowledgeScopeDirectoryPort directory;

    public KnowledgeAccessPolicy(KnowledgeScopeDirectoryPort directory) {
        this.directory = directory;
    }

    public KnowledgeBaseScope validate(Long tenantId, Integer isSchoolWide,
                                       List<Long> roleIds, List<Long> departmentIds) {
        BinaryFlag schoolWide = BinaryFlag.fromCode(isSchoolWide);
        List<Long> roles = distinct(roleIds);
        List<Long> departments = distinct(departmentIds);
        if (schoolWide == BinaryFlag.YES) {
            return new KnowledgeBaseScope(List.of(), List.of());
        }
        if (!directory.rolesBelongToTenant(tenantId, roles)) {
            throw new ForbiddenOperationException("角色可见范围不属于当前租户");
        }
        if (!directory.departmentsBelongToTenant(tenantId, departments)) {
            throw new ForbiddenOperationException("部门可见范围不属于当前租户");
        }
        return new KnowledgeBaseScope(roles, departments);
    }

    private List<Long> distinct(List<Long> values) {
        if (values == null) {
            return List.of();
        }
        if (values.stream().anyMatch(value -> value == null || value <= 0)) {
            throw new IllegalArgumentException("范围 ID 必须为正整数");
        }
        return values.stream().distinct().toList();
    }
}
