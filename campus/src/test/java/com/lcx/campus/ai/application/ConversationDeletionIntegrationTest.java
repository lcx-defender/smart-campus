package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.Conversation;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import com.lcx.campus.ai.port.MemoryCleanupPort;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.mockito.Mockito.*;

class ConversationDeletionIntegrationTest {
    @Test
    void physicallyDeletesDomainRowsThenClearsRebuildableMemory() {
        CurrentAiUserPort currentUser = mock(CurrentAiUserPort.class);
        ConversationStorePort store = mock(ConversationStorePort.class);
        WorkingMemoryPort memory = mock(WorkingMemoryPort.class);
        when(currentUser.get()).thenReturn(new AiUserContext(11L, 101L, 1001L, null, null));
        when(store.find(11L, 101L, 9L)).thenReturn(Optional.of(
                new Conversation(9L, 11L, 101L, "会话", 0, null, null, null)));
        ConversationApplicationService service = new ConversationApplicationService(currentUser, store, memory);

        service.delete(9L);

        var order = inOrder(store, memory);
        order.verify(store).deleteDomain(11L, 101L, 9L);
        order.verify(memory).delete(11L, 101L, 9L);
        verifyNoMoreInteractions(memory);
    }

    @Test
    void redisFailureEnqueuesPersistentCleanupWithoutRestoringConversation() {
        CurrentAiUserPort currentUser = mock(CurrentAiUserPort.class);
        ConversationStorePort store = mock(ConversationStorePort.class);
        WorkingMemoryPort memory = mock(WorkingMemoryPort.class);
        MemoryCleanupPort cleanup = mock(MemoryCleanupPort.class);
        when(currentUser.get()).thenReturn(new AiUserContext(11L, 101L, 1001L, null, null));
        when(store.find(11L, 101L, 9L)).thenReturn(Optional.of(
                new Conversation(9L, 11L, 101L, "会话", 0, null, null, null)));
        doThrow(new IllegalStateException("redis unavailable")).when(memory).delete(11L, 101L, 9L);

        new ConversationApplicationService(currentUser, store, memory, cleanup).delete(9L);

        verify(store).deleteDomain(11L, 101L, 9L);
        verify(cleanup).enqueue(11L, 101L, 9L);
    }
}
