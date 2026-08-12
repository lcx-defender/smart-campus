package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.ToolConfirmationPort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class ToolConfirmationServiceTest {
    @Test
    void confirmationIsBoundToCurrentUserToolAndParameterHashAndConsumedOnce() {
        CurrentAiUserPort user = mock(CurrentAiUserPort.class);
        ToolConfirmationPort store = mock(ToolConfirmationPort.class);
        when(user.get()).thenReturn(new AiUserContext(11L, 101L, 1L, null, null));
        when(store.consume(11L, 101L, 9L, "approve-leave", "hash")).thenReturn(true, false);
        ToolConfirmationService service = new ToolConfirmationService(user, store);

        assertTrue(service.consume(9L, "approve-leave", "hash"));
        assertFalse(service.consume(9L, "approve-leave", "hash"));
    }
}
