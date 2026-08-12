package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.model.ConversationMessage;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ConversationContextServiceTest {
    @Test
    void rebuildsFromMysqlWhenRedisIsMissing() {
        ConversationStorePort store = mock(ConversationStorePort.class);
        WorkingMemoryPort memory = mock(WorkingMemoryPort.class);
        when(memory.get(11L, 101L, 9L)).thenReturn(Optional.empty());
        when(store.recentMessages(11L, 101L, 9L, 20)).thenReturn(List.of(
                new ConversationMessage(1L, 9L, 0, 2, "问题", null, null, null, null)));
        ConversationContextService service = new ConversationContextService(store, memory, 20,
                Duration.ofMinutes(30));

        var turns = service.load(11L, 101L, 9L);

        assertEquals("问题", turns.get(0).content());
        verify(memory).replace(eq(11L), eq(101L), eq(9L), anyList(), eq(Duration.ofMinutes(30)));
    }
}
