package com.lcx.campus.ai.infrastructure.security;

import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.domain.dto.LoginUser;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.mapper.IdentityRoleMapper;
import com.lcx.campus.utils.SecurityUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SecurityContextCurrentAiUserAdapter implements CurrentAiUserPort {

    private final IdentityRoleMapper identityRoleMapper;
    private final JdbcTemplate jdbcTemplate;

    public SecurityContextCurrentAiUserAdapter(IdentityRoleMapper identityRoleMapper, JdbcTemplate jdbcTemplate) {
        this.identityRoleMapper = identityRoleMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AiUserContext get() {
        LoginUser login = SecurityUtils.getLoginUser();
        List<Long> roleIds = identityRoleMapper.selectByIdentityId(login.getIdentityId()).stream()
                .filter(item -> login.getTenantId().equals(item.getTenantId()))
                .map(item -> item.getRoleId()).distinct().toList();
        return new AiUserContext(login.getTenantId(), login.getUserId(), login.getIdentityId(),
                roleIds, resolveDepartments(login));
    }

    private List<Long> resolveDepartments(LoginUser login) {
        List<Long> result = new ArrayList<>();
        result.add(login.getTenantId());
        String type = login.getCurrentUserType();
        if (UserType.TEACHER.getCode().equals(type)) {
            result.addAll(queryIds("SELECT dept_id FROM teacher WHERE identity_id = ? AND tenant_id = ?",
                    login.getIdentityId(), login.getTenantId()));
        } else if (UserType.STUDENT.getCode().equals(type)) {
            result.addAll(queryIds("SELECT institute_id FROM student WHERE identity_id = ? AND tenant_id = ? UNION " +
                            "SELECT major_id FROM student WHERE identity_id = ? AND tenant_id = ? UNION " +
                            "SELECT class_id FROM student WHERE identity_id = ? AND tenant_id = ?",
                    login.getIdentityId(), login.getTenantId(), login.getIdentityId(), login.getTenantId(),
                    login.getIdentityId(), login.getTenantId()));
        } else if (UserType.STAFF.getCode().equals(type)) {
            result.addAll(queryIds("SELECT dept_id FROM staff WHERE identity_id = ? AND tenant_id = ?",
                    login.getIdentityId(), login.getTenantId()));
        }
        return result.stream().filter(value -> value != null).distinct().toList();
    }

    private List<Long> queryIds(String sql, Object... args) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong(1), args);
    }
}
