package com.lcx.campus.ai.application;

import com.lcx.campus.ai.application.retrieval.AuthorizedRetrievalService;
import com.lcx.campus.ai.port.ChatModelPort;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class KnowledgeAnswerApplicationServiceTest {
    @Test
    void insufficientEvidenceDoesNotCallModel() {
        AuthorizedRetrievalService retrieval = mock(AuthorizedRetrievalService.class);
        ChatModelPort model = mock(ChatModelPort.class);
        when(retrieval.retrieve(anyString(), anyList(), anyInt(), anyInt())).thenReturn(List.of());
        KnowledgeAnswerApplicationService service = new KnowledgeAnswerApplicationService(retrieval, model);

        service.answer("问题", List.of(1L), event -> { });

        verifyNoInteractions(model);
    }
}
