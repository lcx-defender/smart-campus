package com.lcx.campus.ai.application;

import com.lcx.campus.ai.application.prompt.KnowledgeAnswerPromptFactory;
import com.lcx.campus.ai.application.retrieval.AuthorizedRetrievalService;
import com.lcx.campus.ai.domain.enums.AiMessageStatus;
import com.lcx.campus.ai.domain.enums.AnswerEventType;
import com.lcx.campus.ai.domain.model.AnswerEvent;
import com.lcx.campus.ai.domain.model.ChatGenerationRequest;
import com.lcx.campus.ai.port.ChatModelPort;

import java.util.List;
import java.util.function.Consumer;

public class KnowledgeAnswerApplicationService {
    private final AuthorizedRetrievalService retrieval;
    private final ChatModelPort model;
    private final KnowledgeAnswerPromptFactory prompts = new KnowledgeAnswerPromptFactory();

    public KnowledgeAnswerApplicationService(AuthorizedRetrievalService retrieval, ChatModelPort model) {
        this.retrieval = retrieval; this.model = model;
    }

    public void answer(String question, List<Long> knowledgeBaseIds, Consumer<AnswerEvent> events) {
        answer(question, knowledgeBaseIds, List.of(), events);
    }

    public void answer(String question, List<Long> knowledgeBaseIds,
                       List<ChatGenerationRequest.ChatTurn> history, Consumer<AnswerEvent> events) {
        events.accept(new AnswerEvent(AnswerEventType.STARTED.getCode(), AiMessageStatus.PENDING.getCode(),
                null, null, null));
        var evidence = retrieval.retrieve(question, knowledgeBaseIds, 30, 30);
        if (evidence.isEmpty()) {
            events.accept(new AnswerEvent(AnswerEventType.REFUSED.getCode(), AiMessageStatus.COMPLETED.getCode(),
                    "知识库暂无足够可靠的依据回答该问题。", null, "INSUFFICIENT_EVIDENCE"));
            return;
        }
        model.stream(new ChatGenerationRequest(prompts.systemPrompt(), history,
                prompts.questionWithEvidence(question, evidence)), new ChatModelPort.ChatTokenListener() {
            @Override public void onToken(String token) {
                events.accept(new AnswerEvent(AnswerEventType.DELTA.getCode(), AiMessageStatus.STREAMING.getCode(),
                        token, null, null));
            }
            @Override public void onComplete() {
                evidence.forEach(item -> events.accept(new AnswerEvent(AnswerEventType.CITATION.getCode(),
                        AiMessageStatus.COMPLETED.getCode(), null, item, null)));
                events.accept(new AnswerEvent(AnswerEventType.COMPLETED.getCode(),
                        AiMessageStatus.COMPLETED.getCode(), null, null, null));
            }
            @Override public void onError(Throwable error) {
                events.accept(new AnswerEvent(AnswerEventType.FAILED.getCode(), AiMessageStatus.FAILED.getCode(),
                        null, null, "MODEL_UNAVAILABLE"));
            }
        });
    }
}
