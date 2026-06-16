package com.lcx.campus.controller;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IDormRoomService;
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
class DormRoomControllerTest {

    @Mock
    private IDormRoomService dormRoomService;

    private DormRoomController controller;

    @BeforeEach
    void setUp() {
        controller = new DormRoomController();
        ReflectionTestUtils.setField(controller, "dormRoomService", dormRoomService);
    }

    @Test
    void addReturnsSuccessWhenRoomIsCreated() {
        DormRoom room = new DormRoom();
        when(dormRoomService.addRoom(room)).thenReturn(true);

        Result result = controller.add(room);

        assertEquals(HttpStatus.SUCCESS, result.getCode());
        verify(dormRoomService).addRoom(room);
    }

    @Test
    void editReturnsFailWhenRoomUpdateFails() {
        DormRoom room = new DormRoom();
        when(dormRoomService.updateRoom(room)).thenReturn(false);

        Result result = controller.edit(room);

        assertEquals(HttpStatus.FAIL, result.getCode());
        verify(dormRoomService).updateRoom(room);
    }
}
