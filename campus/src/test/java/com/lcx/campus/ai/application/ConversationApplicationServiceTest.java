package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.Conversation;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ConversationApplicationServiceTest {
    @Test
    void alwaysUsesCurrentTenantAndUserWhenReadingAndRenaming() {
        CurrentAiUserPort currentUser = mock(CurrentAiUserPort.class);
        ConversationStorePort store = mock(ConversationStorePort.class);
        when(currentUser.get()).thenReturn(new AiUserContext(11L, 101L, 1001L, null, null));
        when(store.find(11L, 101L, 9L)).thenReturn(Optional.of(
                new Conversation(9L, 11L, 101L, "旧标题", 0, null, null, null)));
        ConversationApplicationService service = new ConversationApplicationService(currentUser, store,
                mock(WorkingMemoryPort.class));

        service.rename(9L, "新标题");

        verify(store).rename(11L, 101L, 9L, "新标题");
        verify(store, never()).rename(eq(99L), anyLong(), anyLong(), anyString());
    }

    @Test
    void inaccessibleConversationIsIndistinguishableFromMissingConversation() {
        CurrentAiUserPort currentUser = mock(CurrentAiUserPort.class);
        ConversationStorePort store = mock(ConversationStorePort.class);
        when(currentUser.get()).thenReturn(new AiUserContext(11L, 101L, 1001L, null, null));
        when(store.find(11L, 101L, 9L)).thenReturn(Optional.empty());
        ConversationApplicationService service = new ConversationApplicationService(currentUser, store,
                mock(WorkingMemoryPort.class));

        assertThrows(RuntimeException.class, () -> service.messages(9L, 1, 20));
    }
}
