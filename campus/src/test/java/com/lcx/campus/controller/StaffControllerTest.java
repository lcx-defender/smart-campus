package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.dto.StaffUserDto;
import com.lcx.campus.domain.query.StaffQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IStaffService;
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
class StaffControllerTest {

    @Mock
    private IStaffService staffService;

    private StaffController controller;

    @BeforeEach
    void setUp() {
        controller = new StaffController();
        ReflectionTestUtils.setField(controller, "staffService", staffService);
    }

    @Test
    void addStaffReturnsServiceResult() {
        StaffUserDto dto = new StaffUserDto();
        when(staffService.addStaff(dto)).thenReturn(1L);

        Result result = controller.addStaff(dto);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(staffService).addStaff(dto);
    }

    @Test
    void pageListDelegatesToService() {
        StaffQuery staff = new StaffQuery();
        when(staffService.pageStaff(staff)).thenReturn(new PageVo<>());

        Result result = controller.pageList(staff);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(staffService).pageStaff(staff);
    }
}
