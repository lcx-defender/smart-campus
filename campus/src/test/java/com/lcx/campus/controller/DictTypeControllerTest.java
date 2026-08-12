package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.DictTypeSaveDto;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDictTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DictTypeControllerTest {

    private IDictTypeService service;
    private DictTypeController controller;

    @BeforeEach
    void setUp() {
        service = mock(IDictTypeService.class);
        controller = new DictTypeController();
        ReflectionTestUtils.setField(controller, "dictTypeService", service);
    }

    @Test
    void pageListUsesPostAndDelegatesQuery() throws Exception {
        DictTypeQuery query = new DictTypeQuery();
        controller.pageList(query);
        verify(service).pageList(query);
        assertNotNull(DictTypeController.class.getMethod("pageList", DictTypeQuery.class)
                .getAnnotation(PostMapping.class));
    }

    @Test
    void writeMethodsUseDtoPermissionsAndAudit() throws Exception {
        Method add = DictTypeController.class.getMethod("add", DictTypeSaveDto.class);
        assertEquals("hasAuthority('system:dict:add')", add.getAnnotation(PreAuthorize.class).value());
        assertEquals(BusinessType.INSERT, add.getAnnotation(Log.class).businessType());
    }
}
