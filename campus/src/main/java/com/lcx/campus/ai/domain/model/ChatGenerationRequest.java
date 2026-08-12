package com.lcx.campus.ai.domain.model;

import java.util.List;

public record ChatGenerationRequest(String systemPrompt, List<ChatTurn> history, String userMessage) {

    public ChatGenerationRequest {
        history = List.copyOf(history);
    }

    public record ChatTurn(Integer roleCode, String content) {
    }
}
