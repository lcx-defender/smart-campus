package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.dto.DormAssignmentBatchExecuteDto;
import com.lcx.campus.domain.dto.DormAssignmentBatchPrecheckDto;
import com.lcx.campus.domain.query.DormAssignmentBatchQuery;
import com.lcx.campus.domain.vo.DormAssignmentPrecheckVo;
import com.lcx.campus.domain.vo.DormBedBatchAssignResultVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IDormAssignmentBatchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DormAssignmentBatchControllerTest {

    @Mock
    private IDormAssignmentBatchService batchService;

    private DormAssignmentBatchController controller;

    @BeforeEach
    void setUp() {
        controller = new DormAssignmentBatchController();
        ReflectionTestUtils.setField(controller, "batchService", batchService);
    }

    @Test
    void precheckDelegatesToService() {
        DormAssignmentBatchPrecheckDto dto = new DormAssignmentBatchPrecheckDto();
        when(batchService.precheck(dto)).thenReturn(new DormAssignmentPrecheckVo());

        Result result = controller.precheck(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(batchService).precheck(dto);
    }

    @Test
    void executeDelegatesToService() {
        DormAssignmentBatchExecuteDto dto = new DormAssignmentBatchExecuteDto();
        when(batchService.execute(dto)).thenReturn(new DormBedBatchAssignResultVo());

        Result result = controller.execute(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(batchService).execute(dto);
    }

    @Test
    void pageListDelegatesToService() {
        DormAssignmentBatchQuery query = new DormAssignmentBatchQuery();
        when(batchService.pageBatch(query)).thenReturn(new PageVo<>());

        Result result = controller.pageList(query);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(batchService).pageBatch(query);
    }
}
