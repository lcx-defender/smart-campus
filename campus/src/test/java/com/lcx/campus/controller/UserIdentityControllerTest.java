package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IUserIdentityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserIdentityControllerTest {

    @Mock
    private IUserIdentityService userIdentityService;

    private UserIdentityController controller;

    @BeforeEach
    void setUp() {
        controller = new UserIdentityController();
        ReflectionTestUtils.setField(controller, "userIdentityService", userIdentityService);
    }

    @Test
    void listCurrentUserIdentitiesReturnsServiceResult() {
        List<UserIdentity> identities = List.of(new UserIdentity().setIdentityId(1L));
        when(userIdentityService.listCurrentUserIdentities()).thenReturn(identities);

        Result result = controller.listCurrentUserIdentities();

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        assertSame(identities, result.getData());
        verify(userIdentityService).listCurrentUserIdentities();
    }

    @Test
    void switchIdentityReturnsServiceResult() {
        when(userIdentityService.switchCurrentIdentity(2L)).thenReturn("token-value");

        Result result = controller.switchIdentity(2L);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        assertEquals("token-value", result.getData());
        verify(userIdentityService).switchCurrentIdentity(2L);
    }
}
