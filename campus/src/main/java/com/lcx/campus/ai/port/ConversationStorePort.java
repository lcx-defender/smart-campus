package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.Conversation;
import com.lcx.campus.ai.domain.model.ConversationMessage;
import com.lcx.campus.ai.domain.model.ConversationPage;

import java.util.List;
import java.util.Optional;
import com.lcx.campus.ai.domain.model.RetrievalCandidate;

public interface ConversationStorePort {
    Long create(Long tenantId, Long userId, String title, Integer status);
    Optional<Conversation> find(Long tenantId, Long userId, Long conversationId);
    ConversationPage<Conversation> page(Long tenantId, Long userId, int pageNo, int pageSize);
    ConversationPage<ConversationMessage> messages(Long tenantId, Long userId, Long conversationId,
                                                   int pageNo, int pageSize);
    List<ConversationMessage> recentMessages(Long tenantId, Long userId, Long conversationId, int limit);
    void rename(Long tenantId, Long userId, Long conversationId, String title);
    void deleteDomain(Long tenantId, Long userId, Long conversationId);
    Long appendMessage(Long tenantId, Long userId, Long conversationId, Integer roleCode, Integer status,
                       String content);
    void finishMessage(Long tenantId, Long userId, Long conversationId, Long messageId, Integer status,
                       String content, String errorCode, String errorMessage);
    void saveCitations(Long tenantId, Long userId, Long conversationId, Long messageId,
                       List<RetrievalCandidate> citations);
}
