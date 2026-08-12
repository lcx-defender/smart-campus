package com.lcx.campus.ai.domain.model;

import java.time.LocalDateTime;

public record ToolConfirmationRequest(Long confirmationId, Long tenantId, Long userId, String toolName,
                                      String parameterHash, String impactSummary, Integer status,
                                      LocalDateTime expiresAt) {
}
