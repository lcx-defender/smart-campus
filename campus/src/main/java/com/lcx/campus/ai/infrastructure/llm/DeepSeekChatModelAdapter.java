package com.lcx.campus.ai.infrastructure.llm;

import com.lcx.campus.ai.domain.enums.AiMessageRole;
import com.lcx.campus.ai.domain.model.ChatGenerationRequest;
import com.lcx.campus.ai.port.ChatModelPort;
import dev.langchain4j.data.message.*;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;

import java.util.ArrayList;
import java.util.List;

public class DeepSeekChatModelAdapter implements ChatModelPort {
    private final StreamingChatModel model;

    public DeepSeekChatModelAdapter(StreamingChatModel model) { this.model = model; }

    @Override
    public void stream(ChatGenerationRequest request, ChatTokenListener listener) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(request.systemPrompt()));
        request.history().forEach(turn -> messages.add(toMessage(turn)));
        messages.add(UserMessage.from(request.userMessage()));
        model.chat(messages, new StreamingChatResponseHandler() {
            @Override public void onPartialResponse(String partialResponse) { listener.onToken(partialResponse); }
            @Override public void onCompleteResponse(ChatResponse completeResponse) { listener.onComplete(); }
            @Override public void onError(Throwable error) { listener.onError(error); }
        });
    }

    private ChatMessage toMessage(ChatGenerationRequest.ChatTurn turn) {
        AiMessageRole role = AiMessageRole.fromCode(turn.roleCode());
        return switch (role) {
            case USER -> UserMessage.from(turn.content());
            case ASSISTANT -> AiMessage.from(turn.content());
            case SYSTEM -> SystemMessage.from(turn.content());
        };
    }
}
