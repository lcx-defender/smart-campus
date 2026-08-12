package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.dto.DormBedAssignDto;
import com.lcx.campus.domain.dto.DormBedBatchAssignDto;
import com.lcx.campus.domain.dto.DormBedChangeDto;
import com.lcx.campus.domain.dto.DormBedGenerateDto;
import com.lcx.campus.domain.dto.DormBedOpenSelfSelectDto;
import com.lcx.campus.domain.dto.DormBedSelfSelectDto;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.vo.DormBedBatchAssignResultVo;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IDormBedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DormBedControllerTest {

    @Mock
    private IDormBedService dormBedService;

    private DormBedController controller;

    @BeforeEach
    void setUp() {
        controller = new DormBedController();
        ReflectionTestUtils.setField(controller, "dormBedService", dormBedService);
    }

    @Test
    void batchGenerateReturnsGeneratedCount() {
        DormBedGenerateDto dto = new DormBedGenerateDto();
        dto.setRoomId(10L);
        when(dormBedService.batchGenerate(dto)).thenReturn(4);

        Result result = controller.batchGenerate(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        assertEquals(4, result.getData());
        verify(dormBedService).batchGenerate(dto);
    }

    @Test
    void assignReturnsSuccessWhenServiceSucceeds() {
        DormBedAssignDto dto = new DormBedAssignDto();
        dto.setStudentId(1001L);
        dto.setBedId(2001L);
        when(dormBedService.assignBed(dto)).thenReturn(true);

        Result result = controller.assign(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(dormBedService).assignBed(dto);
    }

    @Test
    void openSelfSelectDelegatesToService() {
        DormBedOpenSelfSelectDto dto = new DormBedOpenSelfSelectDto();
        dto.setBedIds(List.of(2001L, 2002L));
        when(dormBedService.openSelfSelect(dto)).thenReturn(true);

        Result result = controller.openSelfSelect(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(dormBedService).openSelfSelect(dto);
    }

    @Test
    void batchAssignReturnsServiceResult() {
        DormBedBatchAssignDto dto = new DormBedBatchAssignDto();
        dto.setStudentIds(List.of(1001L));
        dto.setBedIds(List.of(2001L));
        DormBedBatchAssignResultVo serviceResult = new DormBedBatchAssignResultVo();
        when(dormBedService.batchAssignBed(dto)).thenReturn(serviceResult);

        Result result = controller.batchAssign(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        assertSame(serviceResult, result.getData());
        verify(dormBedService).batchAssignBed(dto);
    }

    @Test
    void changeReturnsFailWhenServiceFails() {
        DormBedChangeDto dto = new DormBedChangeDto();
        dto.setStudentId(1001L);
        dto.setTargetBedId(2002L);
        dto.setReason("roommate conflict");
        when(dormBedService.changeBed(dto)).thenReturn(false);

        Result result = controller.change(dto);

        assertEquals(HttpStatus.FAIL, result.getCode());
        verify(dormBedService).changeBed(dto);
    }

    @Test
    void studentSelfSelectEndpointsDoNotRequireMenuPermission() throws NoSuchMethodException {
        PreAuthorize listPermission = DormBedController.class
                .getDeclaredMethod("selfSelectList", DormBedQuery.class)
                .getAnnotation(PreAuthorize.class);
        PreAuthorize choosePermission = DormBedController.class
                .getDeclaredMethod("selfSelect", DormBedSelfSelectDto.class)
                .getAnnotation(PreAuthorize.class);

        assertNull(listPermission);
        assertNull(choosePermission);
    }

    @Test
    void dormManagerEndpointsKeepOperationPermissions() throws NoSuchMethodException {
        PreAuthorize selfConfigPermission = DormBedController.class
                .getDeclaredMethod("openSelfSelect", DormBedOpenSelfSelectDto.class)
                .getAnnotation(PreAuthorize.class);
        PreAuthorize assignPermission = DormBedController.class
                .getDeclaredMethod("assign", DormBedAssignDto.class)
                .getAnnotation(PreAuthorize.class);

        assertTrue(selfConfigPermission.value().contains("dorm:bed:self-config"));
        assertTrue(assignPermission.value().contains("dorm:bed:assign"));
    }
}
