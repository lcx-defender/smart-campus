package com.lcx.campus.ai.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBaseSaveRequest;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBaseStatusRequest;
import com.lcx.campus.ai.api.dto.knowledge.KnowledgeBaseView;
import com.lcx.campus.ai.application.KnowledgeBaseApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KnowledgeBaseControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void statusFieldsAreIntegerAcrossRequestAndResponse() throws Exception {
        assertEquals(Integer.class, KnowledgeBaseStatusRequest.class.getDeclaredField("status").getType());
        assertEquals(Integer.class, KnowledgeBaseView.class.getDeclaredField("status").getType());
        assertEquals(Integer.class, KnowledgeBaseSaveRequest.class.getDeclaredField("isSchoolWide").getType());
    }

    @Test
    void statusJsonAcceptsOnlyIntegerNumber() throws Exception {
        assertEquals(1, objectMapper.readValue("{\"status\":1}", KnowledgeBaseStatusRequest.class).getStatus());
        assertThrows(Exception.class,
                () -> objectMapper.readValue("{\"status\":\"1\"}", KnowledgeBaseStatusRequest.class));
        assertThrows(Exception.class,
                () -> objectMapper.readValue("{\"status\":1.5}", KnowledgeBaseStatusRequest.class));
    }

    @Test
    void everyEndpointHasExpectedBackendPermission() throws Exception {
        assertPermission("page", "hasAuthority('ai:knowledge:list')",
                com.lcx.campus.ai.api.dto.knowledge.KnowledgeBasePageRequest.class);
        assertPermission("detail", "hasAuthority('ai:knowledge:query')", Long.class);
        assertPermission("create", "hasAuthority('ai:knowledge:add')", KnowledgeBaseSaveRequest.class);
        assertPermission("update", "hasAuthority('ai:knowledge:edit')", Long.class, KnowledgeBaseSaveRequest.class);
        assertPermission("changeStatus", "hasAuthority('ai:knowledge:edit')", Long.class, KnowledgeBaseStatusRequest.class);
        assertPermission("delete", "hasAuthority('ai:knowledge:remove')", Long.class);
    }

    private void assertPermission(String methodName, String expression, Class<?>... parameterTypes) throws Exception {
        Method method = KnowledgeBaseController.class.getMethod(methodName, parameterTypes);
        assertEquals(expression, method.getAnnotation(PreAuthorize.class).value());
    }
}
