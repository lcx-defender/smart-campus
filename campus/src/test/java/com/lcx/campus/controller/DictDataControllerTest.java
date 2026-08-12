package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DictDataSaveDto;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDictDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DictDataControllerTest {

    private IDictDataService service;
    private DictDataController controller;

    @BeforeEach
    void setUp() {
        service = mock(IDictDataService.class);
        controller = new DictDataController();
        ReflectionTestUtils.setField(controller, "dictDataService", service);
    }

    @Test
    void businessReadReturnsEmptyListWithoutManagementPermission() throws Exception {
        when(service.getEnabledOptions("missing_type")).thenReturn(Collections.emptyList());
        controller.dictType("missing_type");
        verify(service).getEnabledOptions("missing_type");

        Method method = DictDataController.class.getMethod("dictType", String.class);
        assertNull(method.getAnnotation(PreAuthorize.class));
    }

    @Test
    void writeMethodUsesDtoPermissionAndAudit() throws Exception {
        Method add = DictDataController.class.getMethod("add", DictDataSaveDto.class);
        assertEquals("hasAuthority('system:dict:add')", add.getAnnotation(PreAuthorize.class).value());
        assertEquals(BusinessType.INSERT, add.getAnnotation(Log.class).businessType());
    }
}
