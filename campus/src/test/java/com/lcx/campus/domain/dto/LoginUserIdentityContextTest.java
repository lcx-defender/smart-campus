package com.lcx.campus.domain.dto;

import com.lcx.campus.domain.po.User;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.utils.SecurityUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoginUserIdentityContextTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginUserCarriesCurrentIdentityContext() {
        User user = new User();
        user.setUserId(1L);
        user.setPassword("pwd");
        LoginUser loginUser = new LoginUser(user, 10L, 100L, UserType.STAFF.getCode(), "宿管张三", Set.of("dorm:bed:assign"));

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities())
        );

        assertEquals(1L, SecurityUtils.getUserId());
        assertEquals(10L, SecurityUtils.getIdentityId());
        assertEquals(100L, SecurityUtils.getTenantId());
        assertEquals(UserType.STAFF.getCode(), SecurityUtils.getCurrentUserType());
    }
}
