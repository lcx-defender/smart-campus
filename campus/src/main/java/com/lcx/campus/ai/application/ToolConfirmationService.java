package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.ToolConfirmationStatus;
import com.lcx.campus.ai.domain.model.ToolConfirmationRequest;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.ToolConfirmationPort;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class ToolConfirmationService {
    private final CurrentAiUserPort currentUser;
    private final ToolConfirmationPort store;
    public ToolConfirmationService(CurrentAiUserPort currentUser, ToolConfirmationPort store) {
        this.currentUser = currentUser; this.store = store;
    }

    public Long request(String toolName, String parameterHash, String impactSummary) {
        var user = currentUser.get();
        return store.create(new ToolConfirmationRequest(null, user.tenantId(), user.userId(), toolName,
                parameterHash, impactSummary, ToolConfirmationStatus.PENDING.getCode(),
                LocalDateTime.now().plus(Duration.ofMinutes(5))));
    }

    public boolean consume(Long confirmationId, String toolName, String parameterHash) {
        var user = currentUser.get();
        return store.consume(user.tenantId(), user.userId(), confirmationId, toolName, parameterHash);
    }
}
