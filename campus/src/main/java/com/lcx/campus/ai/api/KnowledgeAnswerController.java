package com.lcx.campus.ai.api;

import com.lcx.campus.ai.api.dto.answer.KnowledgeAnswerRequest;
import com.lcx.campus.ai.application.ConversationAnswerApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@RestController
@RequestMapping("/ai/conversation")
public class KnowledgeAnswerController {
    private final ConversationAnswerApplicationService service;

    public KnowledgeAnswerController(ConversationAnswerApplicationService service) { this.service = service; }

    @PostMapping(value = "/{conversationId}/answer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter answer(@PathVariable Long conversationId,
                             @Valid @RequestBody KnowledgeAnswerRequest request) {
        SseEmitter emitter = new SseEmitter(0L);
        service.answer(conversationId, request.question(), request.knowledgeBaseIds(), event -> {
            try {
                emitter.send(SseEmitter.event().name("answer").data(event));
                if (event.type().equals(com.lcx.campus.ai.domain.enums.AnswerEventType.COMPLETED.getCode())
                        || event.type().equals(com.lcx.campus.ai.domain.enums.AnswerEventType.FAILED.getCode())
                        || event.type().equals(com.lcx.campus.ai.domain.enums.AnswerEventType.REFUSED.getCode())) {
                    emitter.complete();
                }
            } catch (IOException exception) { emitter.completeWithError(exception); }
        });
        return emitter;
    }
}
