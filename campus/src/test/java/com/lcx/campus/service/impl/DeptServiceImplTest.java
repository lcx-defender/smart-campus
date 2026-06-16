package com.lcx.campus.service.impl;

import com.lcx.campus.exception.common.ForbiddenOperationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeptServiceImplTest {

    @Test
    void deleteDeptRejectsDeptStillReferencedByUsers() {
        DeptServiceImpl deptService = new DeptServiceImpl() {
            @Override
            public boolean hasChildByDeptId(Long deptId) {
                return false;
            }

            @Override
            protected boolean hasUserByDeptId(Long deptId) {
                return true;
            }
        };

        ForbiddenOperationException exception = assertThrows(
                ForbiddenOperationException.class,
                () -> deptService.deleteDept(100L)
        );

        assertEquals("当前部门存在关联用户，不允许删除", exception.getMessage());
    }
}
