package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.ChatGenerationRequest.ChatTurn;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public interface WorkingMemoryPort {

    Optional<List<ChatTurn>> get(Long tenantId, Long userId, Long conversationId);

    void replace(Long tenantId, Long userId, Long conversationId, List<ChatTurn> turns, Duration ttl);

    void delete(Long tenantId, Long userId, Long conversationId);
}
