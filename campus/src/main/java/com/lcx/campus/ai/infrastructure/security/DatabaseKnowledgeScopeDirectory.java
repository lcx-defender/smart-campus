package com.lcx.campus.ai.infrastructure.security;

import com.lcx.campus.ai.port.KnowledgeScopeDirectoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class DatabaseKnowledgeScopeDirectory implements KnowledgeScopeDirectoryPort {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseKnowledgeScopeDirectory(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean rolesBelongToTenant(Long tenantId, List<Long> roleIds) {
        return roleIds.stream().allMatch(roleId -> Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT COUNT(1) > 0 FROM sys_identity_role WHERE tenant_id = ? AND role_id = ?",
                Boolean.class, tenantId, roleId)));
    }

    @Override
    public boolean departmentsBelongToTenant(Long tenantId, List<Long> departmentIds) {
        return departmentIds.stream().allMatch(departmentId -> belongsToTree(tenantId, departmentId));
    }

    private boolean belongsToTree(Long tenantId, Long departmentId) {
        Long current = departmentId;
        for (int depth = 0; depth < 32 && current != null; depth++) {
            if (Objects.equals(current, tenantId)) {
                return true;
            }
            List<Long> parentIds = jdbcTemplate.query(
                    "SELECT parent_id FROM sys_dept WHERE dept_id = ? AND del_flag = '0'",
                    (rs, rowNum) -> rs.getLong(1), current);
            if (parentIds.isEmpty() || Objects.equals(parentIds.get(0), current) || parentIds.get(0) == 0L) {
                return false;
            }
            current = parentIds.get(0);
        }
        return false;
    }
}
