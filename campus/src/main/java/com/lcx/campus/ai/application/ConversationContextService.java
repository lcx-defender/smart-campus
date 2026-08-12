package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.model.ChatGenerationRequest.ChatTurn;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.WorkingMemoryPort;

import java.time.Duration;
import java.util.List;

public class ConversationContextService {
    private final ConversationStorePort store;
    private final WorkingMemoryPort memory;
    private final int recentMessageCount;
    private final Duration ttl;

    public ConversationContextService(ConversationStorePort store, WorkingMemoryPort memory,
                                      int recentMessageCount, Duration ttl) {
        this.store = store; this.memory = memory; this.recentMessageCount = recentMessageCount; this.ttl = ttl;
    }

    public List<ChatTurn> load(Long tenantId, Long userId, Long conversationId) {
        try {
            var cached = memory.get(tenantId, userId, conversationId);
            if (cached.isPresent()) return cached.get();
        } catch (RuntimeException ignored) {
            // Redis 是可重建派生数据，读取故障时必须回源 MySQL。
        }
        List<ChatTurn> rebuilt = store.recentMessages(tenantId, userId, conversationId, recentMessageCount).stream()
                .map(message -> new ChatTurn(message.roleCode(), message.content())).toList();
        try { memory.replace(tenantId, userId, conversationId, rebuilt, ttl); }
        catch (RuntimeException ignored) { /* 不影响 MySQL 事实历史读取 */ }
        return rebuilt;
    }

    public void refresh(Long tenantId, Long userId, Long conversationId) {
        List<ChatTurn> rebuilt = store.recentMessages(tenantId, userId, conversationId, recentMessageCount).stream()
                .map(message -> new ChatTurn(message.roleCode(), message.content())).toList();
        try { memory.replace(tenantId, userId, conversationId, rebuilt, ttl); }
        catch (RuntimeException ignored) { /* MySQL 仍是事实源 */ }
    }
}
