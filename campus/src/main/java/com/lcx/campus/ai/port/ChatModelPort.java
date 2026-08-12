package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.ChatGenerationRequest;

public interface ChatModelPort {

    void stream(ChatGenerationRequest request, ChatTokenListener listener);

    interface ChatTokenListener {
        void onToken(String token);
        void onComplete();
        void onError(Throwable error);
    }
}
