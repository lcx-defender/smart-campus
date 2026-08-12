package com.lcx.campus.ai.infrastructure.llm;

import com.lcx.campus.ai.domain.model.ChatGenerationRequest;
import com.lcx.campus.ai.port.ChatModelPort.ChatTokenListener;
import dev.langchain4j.model.chat.StreamingChatModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class DeepSeekChatModelAdapterTest {
    @Test
    void delegatesToLangChain4jWithoutExposingProviderTypes() {
        StreamingChatModel model = mock(StreamingChatModel.class);
        DeepSeekChatModelAdapter adapter = new DeepSeekChatModelAdapter(model);
        adapter.stream(new ChatGenerationRequest("system", List.of(), "问题"), mock(ChatTokenListener.class));
        verify(model).chat(anyList(), any());
    }
}
