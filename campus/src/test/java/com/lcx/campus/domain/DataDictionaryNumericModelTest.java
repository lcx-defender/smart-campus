package com.lcx.campus.domain;

import com.lcx.campus.domain.po.Dept;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.po.DictType;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.po.LeaveInfo;
import com.lcx.campus.domain.po.Role;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.enums.ApprovalStatus;
import com.lcx.campus.enums.PositionStatus;
import com.lcx.campus.enums.SexType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataDictionaryNumericModelTest {

    @Test
    void dictionaryEntitiesUseIntegerCodes() throws Exception {
        assertEquals(Integer.class, DictData.class.getDeclaredField("dictValue").getType());
        assertEquals(Integer.class, DictData.class.getDeclaredField("dictSort").getType());
        assertEquals(Integer.class, DictData.class.getDeclaredField("isDefault").getType());
        assertEquals(Integer.class, DictData.class.getDeclaredField("dictStatus").getType());
        assertEquals(Integer.class, DictType.class.getDeclaredField("status").getType());
    }

    @Test
    void dictionaryEnumsExposeExplicitIntegerCodes() throws Exception {
        assertIntegerCode(SexType.class, "MALE", 0);
        assertIntegerCode(ApprovalStatus.class, "APPROVED", 1);
        assertIntegerCode(PositionStatus.class, "ON_JOB", 0);
    }

    @Test
    void coreBusinessModelsUseIntegerDictionaryValues() throws Exception {
        assertEquals(Integer.class, User.class.getDeclaredField("sex").getType());
        assertEquals(Integer.class, User.class.getDeclaredField("userStatus").getType());
        assertEquals(Integer.class, Role.class.getDeclaredField("roleStatus").getType());
        assertEquals(Integer.class, Dept.class.getDeclaredField("status").getType());
        assertEquals(Integer.class, LeaveInfo.class.getDeclaredField("leaveType").getType());
        assertEquals(Integer.class, LeaveInfo.class.getDeclaredField("approvalStatus").getType());
        assertEquals(Integer.class, DormBed.class.getDeclaredField("status").getType());
    }

    private <E extends Enum<E>> void assertIntegerCode(Class<E> enumType, String name, int expectedCode)
            throws Exception {
        Method getCode = enumType.getMethod("getCode");
        assertEquals(Integer.class, getCode.getReturnType());
        assertEquals(expectedCode, getCode.invoke(Enum.valueOf(enumType, name)));
    }
}
