package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.ToolConfirmationRequest;
import java.time.LocalDateTime;

public interface ToolConfirmationPort {
    Long create(ToolConfirmationRequest request);
    boolean consume(Long tenantId, Long userId, Long confirmationId, String toolName, String parameterHash);
    void reject(Long tenantId, Long userId, Long confirmationId, LocalDateTime now);
}
