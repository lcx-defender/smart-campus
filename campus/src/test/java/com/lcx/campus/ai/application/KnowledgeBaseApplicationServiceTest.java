package com.lcx.campus.ai.application;

import com.lcx.campus.ai.domain.enums.KnowledgeBaseStatus;
import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.KnowledgeBase;
import com.lcx.campus.ai.domain.model.KnowledgeBaseScope;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.KnowledgeBaseStorePort;
import com.lcx.campus.ai.port.KnowledgeScopeDirectoryPort;
import com.lcx.campus.exception.common.ForbiddenOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KnowledgeBaseApplicationServiceTest {

    private KnowledgeBaseStorePort store;
    private KnowledgeScopeDirectoryPort directory;
    private CurrentAiUserPort currentUser;
    private KnowledgeBaseApplicationService service;

    @BeforeEach
    void setUp() {
        store = mock(KnowledgeBaseStorePort.class);
        directory = mock(KnowledgeScopeDirectoryPort.class);
        currentUser = mock(CurrentAiUserPort.class);
        service = new KnowledgeBaseApplicationService(store, directory, currentUser);
        when(currentUser.get()).thenReturn(new AiUserContext(11L, 101L, 1001L, List.of(7L), List.of(21L)));
    }

    @Test
    void createUsesServerTenantAndRejectsRoleOutsideTenant() {
        when(directory.rolesBelongToTenant(11L, List.of(7L, 8L))).thenReturn(false);

        assertThrows(ForbiddenOperationException.class, () -> service.create(
                "学生手册", "说明", 0, List.of(7L, 8L), List.of()));

        verify(store, never()).save(any(), any());
    }

    @Test
    void createRejectsDepartmentOutsideTenantTree() {
        when(directory.rolesBelongToTenant(11L, List.of())).thenReturn(true);
        when(directory.departmentsBelongToTenant(11L, List.of(99L))).thenReturn(false);

        assertThrows(ForbiddenOperationException.class, () -> service.create(
                "宿管制度", "说明", 0, List.of(), List.of(99L)));
    }

    @Test
    void crossTenantIdLooksAbsent() {
        when(store.findDetails(11L, 900L)).thenReturn(Optional.empty());

        assertThrows(com.lcx.campus.exception.common.DataNotFoundException.class,
                () -> service.detail(900L));

        verify(store).findDetails(11L, 900L);
    }

    @Test
    void integerStatusIsValidatedByEnumAndUpdatedWithinTenant() {
        KnowledgeBase existing = new KnowledgeBase(88L, 11L, "校规", "", 0, 1, 101L, 101L);
        when(store.findById(11L, 88L)).thenReturn(Optional.of(existing));

        service.changeStatus(88L, KnowledgeBaseStatus.DISABLED.getCode());

        verify(store).updateStatus(11L, 88L, 101L, 1);
        assertThrows(IllegalArgumentException.class, () -> service.changeStatus(88L, 99));
    }

    @Test
    void createPersistsImmutableThreeLevelScope() {
        when(directory.rolesBelongToTenant(11L, List.of(7L))).thenReturn(true);
        when(directory.departmentsBelongToTenant(11L, List.of(21L))).thenReturn(true);
        when(store.save(any(), any())).thenAnswer(invocation -> {
            KnowledgeBase value = invocation.getArgument(0);
            KnowledgeBaseScope scope = invocation.getArgument(1);
            assertEquals(11L, value.tenantId());
            assertEquals(101L, value.createBy());
            assertEquals(List.of(7L), scope.roleIds());
            assertEquals(List.of(21L), scope.departmentIds());
            return 66L;
        });

        assertEquals(66L, service.create("校纪", "说明", 0, List.of(7L), List.of(21L)));
    }
}
