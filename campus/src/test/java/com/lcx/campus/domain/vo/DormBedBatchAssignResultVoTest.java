package com.lcx.campus.domain.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DormBedBatchAssignResultVoTest {

    @Test
    void addSuccessAndFailMaintainCountersAndItems() {
        DormBedBatchAssignResultVo result = new DormBedBatchAssignResultVo();

        result.addSuccess(1001L, 2001L);
        result.addFail(1002L, 2002L, "gender mismatch");

        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailCount());
        assertEquals(2, result.getItems().size());

        DormBedBatchAssignResultVo.Item successItem = result.getItems().get(0);
        assertEquals(1001L, successItem.getStudentId());
        assertEquals(2001L, successItem.getBedId());
        assertTrue(successItem.getSuccess());

        DormBedBatchAssignResultVo.Item failItem = result.getItems().get(1);
        assertEquals(1002L, failItem.getStudentId());
        assertEquals(2002L, failItem.getBedId());
        assertFalse(failItem.getSuccess());
        assertEquals("gender mismatch", failItem.getReason());
    }
}
