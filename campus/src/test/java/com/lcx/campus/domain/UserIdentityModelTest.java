package com.lcx.campus.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lcx.campus.domain.dto.StaffUserDto;
import com.lcx.campus.domain.po.IdentityRole;
import com.lcx.campus.domain.po.Staff;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.enums.UserType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserIdentityModelTest {

    @Test
    void userAccountDoesNotStoreFixedUserType() {
        boolean hasUserType = Arrays.stream(User.class.getDeclaredFields())
                .map(Field::getName)
                .anyMatch("userType"::equals);

        assertFalse(hasUserType);
    }

    @Test
    void identityAndStaffTablesAreMapped() {
        assertEquals("user_identity", UserIdentity.class.getAnnotation(TableName.class).value());
        assertEquals("staff", Staff.class.getAnnotation(TableName.class).value());
        assertEquals("sys_identity_role", IdentityRole.class.getAnnotation(TableName.class).value());
    }

    @Test
    void userIdentityContainsTenantAndCurrentType() throws NoSuchFieldException {
        assertNotNull(UserIdentity.class.getDeclaredField("identityId"));
        assertNotNull(UserIdentity.class.getDeclaredField("userId"));
        assertNotNull(UserIdentity.class.getDeclaredField("tenantId"));
        assertNotNull(UserIdentity.class.getDeclaredField("userType"));
        assertNotNull(UserIdentity.class.getDeclaredField("isDefault"));
    }

    @Test
    void staffUserTypeIsAvailable() {
        assertEquals("3", UserType.STAFF.getCode());
        assertEquals("职工", UserType.STAFF.getName());
    }
    @Test
    void staffUserDtoDoesNotExposeUnusedUsernameField() {
        boolean hasUsername = Arrays.stream(StaffUserDto.class.getDeclaredFields())
                .map(Field::getName)
                .anyMatch("username"::equals);

        assertFalse(hasUsername);
    }
}
