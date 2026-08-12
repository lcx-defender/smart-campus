package com.lcx.campus.ai.port;

import java.util.List;

public interface KnowledgeScopeDirectoryPort {
    boolean rolesBelongToTenant(Long tenantId, List<Long> roleIds);

    boolean departmentsBelongToTenant(Long tenantId, List<Long> departmentIds);
}
