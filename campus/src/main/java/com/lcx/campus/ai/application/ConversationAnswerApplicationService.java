package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.AiMessageRole;
import com.lcx.campus.ai.domain.enums.AiMessageStatus;
import com.lcx.campus.ai.domain.enums.AnswerEventType;
import com.lcx.campus.ai.domain.model.*;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.exception.common.DataNotFoundException;
import org.springframework.stereotype.Service;
import com.lcx.campus.ai.port.AiRateLimitPort;
import com.lcx.campus.exception.common.BusinessException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Service
public class ConversationAnswerApplicationService {
    private final CurrentAiUserPort currentUser;
    private final ConversationStorePort store;
    private final ConversationContextService context;
    private final KnowledgeAnswerApplicationService answerService;
    private final AiRateLimitPort rateLimiter;

    public ConversationAnswerApplicationService(CurrentAiUserPort currentUser, ConversationStorePort store,
                                                ConversationContextService context,
                                                KnowledgeAnswerApplicationService answerService,
                                                AiRateLimitPort rateLimiter) {
        this.currentUser = currentUser; this.store = store; this.context = context; this.answerService = answerService;
        this.rateLimiter = rateLimiter;
    }

    public void answer(Long conversationId, String question, List<Long> knowledgeBaseIds,
                       Consumer<AnswerEvent> downstream) {
        AiUserContext user = currentUser.get();
        if (!rateLimiter.allowAnswer(user.tenantId(), user.userId(), 30, java.time.Duration.ofMinutes(1))) {
            throw new BusinessException("问答请求过于频繁，请稍后再试");
        }
        store.find(user.tenantId(), user.userId(), conversationId)
                .orElseThrow(() -> new DataNotFoundException("会话不存在"));
        List<ChatGenerationRequest.ChatTurn> history = context.load(user.tenantId(), user.userId(), conversationId);
        store.appendMessage(user.tenantId(), user.userId(), conversationId, AiMessageRole.USER.getCode(),
                AiMessageStatus.COMPLETED.getCode(), question);
        Long assistantId = store.appendMessage(user.tenantId(), user.userId(), conversationId,
                AiMessageRole.ASSISTANT.getCode(), AiMessageStatus.PENDING.getCode(), "");
        StringBuilder content = new StringBuilder();
        List<RetrievalCandidate> citations = new ArrayList<>();
        answerService.answer(question, knowledgeBaseIds, history, event -> {
            if (AnswerEventType.DELTA.getCode().equals(event.type()) && event.content() != null) {
                content.append(event.content());
            }
            if (AnswerEventType.REFUSED.getCode().equals(event.type()) && event.content() != null) {
                content.append(event.content());
            }
            if (event.citation() != null) citations.add(event.citation());
            if (AnswerEventType.COMPLETED.getCode().equals(event.type())
                    || AnswerEventType.REFUSED.getCode().equals(event.type())) {
                store.finishMessage(user.tenantId(), user.userId(), conversationId, assistantId,
                        AiMessageStatus.COMPLETED.getCode(), content.toString(), event.errorCode(), null);
                store.saveCitations(user.tenantId(), user.userId(), conversationId, assistantId, citations);
                context.refresh(user.tenantId(), user.userId(), conversationId);
            } else if (AnswerEventType.FAILED.getCode().equals(event.type())) {
                store.finishMessage(user.tenantId(), user.userId(), conversationId, assistantId,
                        AiMessageStatus.FAILED.getCode(), content.toString(), event.errorCode(), "模型服务暂不可用");
            }
            downstream.accept(event);
        });
    }
}
