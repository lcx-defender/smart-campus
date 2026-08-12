package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lcx.campus.ai.domain.enums.ToolConfirmationStatus;
import com.lcx.campus.ai.domain.model.ToolConfirmationRequest;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiToolConfirmationMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiToolConfirmationPo;
import com.lcx.campus.ai.port.ToolConfirmationPort;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public class AiToolConfirmationRepository implements ToolConfirmationPort {
    private final AiToolConfirmationMapper mapper;
    public AiToolConfirmationRepository(AiToolConfirmationMapper mapper) { this.mapper = mapper; }

    @Override
    public Long create(ToolConfirmationRequest value) {
        AiToolConfirmationPo po = new AiToolConfirmationPo();
        po.setTenantId(value.tenantId()); po.setUserId(value.userId()); po.setToolName(value.toolName());
        po.setParameterHash(value.parameterHash()); po.setImpactSummary(value.impactSummary());
        po.setStatus(ToolConfirmationStatus.PENDING.getCode()); po.setExpiresAt(value.expiresAt());
        po.setCreateTime(LocalDateTime.now()); mapper.insert(po); return po.getToolConfirmationId();
    }

    @Override
    public boolean consume(Long tenantId, Long userId, Long confirmationId, String toolName, String parameterHash) {
        AiToolConfirmationPo changes = new AiToolConfirmationPo();
        changes.setStatus(ToolConfirmationStatus.CONSUMED.getCode()); changes.setConsumedAt(LocalDateTime.now());
        return mapper.update(changes, new UpdateWrapper<AiToolConfirmationPo>()
                .eq("tenant_id", tenantId).eq("user_id", userId).eq("tool_confirmation_id", confirmationId)
                .eq("tool_name", toolName).eq("parameter_hash", parameterHash)
                .eq("status", ToolConfirmationStatus.PENDING.getCode()).gt("expires_at", LocalDateTime.now())) == 1;
    }

    @Override
    public void reject(Long tenantId, Long userId, Long confirmationId, LocalDateTime now) {
        AiToolConfirmationPo changes = new AiToolConfirmationPo();
        changes.setStatus(ToolConfirmationStatus.REJECTED.getCode()); changes.setConsumedAt(now);
        mapper.update(changes, new UpdateWrapper<AiToolConfirmationPo>().eq("tenant_id", tenantId)
                .eq("user_id", userId).eq("tool_confirmation_id", confirmationId)
                .eq("status", ToolConfirmationStatus.PENDING.getCode()));
    }
}
