package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.AiConversationStatus;
import com.lcx.campus.ai.domain.model.*;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import com.lcx.campus.ai.port.MemoryCleanupPort;
import com.lcx.campus.exception.common.DataNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class ConversationApplicationService {
    private final CurrentAiUserPort currentUser;
    private final ConversationStorePort store;
    private final WorkingMemoryPort memory;
    private final MemoryCleanupPort cleanup;

    public ConversationApplicationService(CurrentAiUserPort currentUser, ConversationStorePort store,
                                          WorkingMemoryPort memory) {
        this(currentUser, store, memory, new MemoryCleanupPort() {
            public void enqueue(Long tenantId, Long userId, Long conversationId) { }
            public java.util.Optional<com.lcx.campus.ai.domain.model.MemoryCleanupJob> claimDue() {
                return java.util.Optional.empty();
            }
            public void complete(Long jobId) { }
            public void retry(Long jobId, Integer attemptCount, String errorMessage) { }
        });
    }

    @Autowired
    public ConversationApplicationService(CurrentAiUserPort currentUser, ConversationStorePort store,
                                          WorkingMemoryPort memory, MemoryCleanupPort cleanup) {
        this.currentUser = currentUser; this.store = store; this.memory = memory;
        this.cleanup = cleanup;
    }

    public Long create(String title) {
        AiUserContext user = currentUser.get();
        return store.create(user.tenantId(), user.userId(), normalizeTitle(title),
                AiConversationStatus.ACTIVE.getCode());
    }

    public ConversationPage<Conversation> page(Integer pageNo, Integer pageSize) {
        AiUserContext user = currentUser.get();
        return store.page(user.tenantId(), user.userId(), normalizePage(pageNo), normalizeSize(pageSize));
    }

    public void rename(Long conversationId, String title) {
        AiUserContext user = currentUser.get();
        requireOwned(user, conversationId);
        store.rename(user.tenantId(), user.userId(), conversationId, normalizeTitle(title));
    }

    public ConversationPage<ConversationMessage> messages(Long conversationId, Integer pageNo, Integer pageSize) {
        AiUserContext user = currentUser.get();
        requireOwned(user, conversationId);
        return store.messages(user.tenantId(), user.userId(), conversationId,
                normalizePage(pageNo), normalizeSize(pageSize));
    }

    public void delete(Long conversationId) {
        AiUserContext user = currentUser.get();
        requireOwned(user, conversationId);
        store.deleteDomain(user.tenantId(), user.userId(), conversationId);
        try { memory.delete(user.tenantId(), user.userId(), conversationId); }
        catch (RuntimeException ignored) {
            cleanup.enqueue(user.tenantId(), user.userId(), conversationId);
        }
    }

    private void requireOwned(AiUserContext user, Long conversationId) {
        store.find(user.tenantId(), user.userId(), conversationId)
                .orElseThrow(() -> new DataNotFoundException("会话不存在"));
    }
    private String normalizeTitle(String value) {
        String title = value == null ? "" : value.trim();
        if (title.isEmpty()) return "新会话";
        if (title.length() > 100) throw new IllegalArgumentException("会话标题不能超过100个字符");
        return title;
    }
    private int normalizePage(Integer value) { return value == null || value < 1 ? 1 : value; }
    private int normalizeSize(Integer value) { return value == null ? 20 : Math.min(100, Math.max(1, value)); }
}
