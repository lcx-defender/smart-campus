package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.query.DormRoomQuery;
import com.lcx.campus.domain.vo.DormRoomVo;
import com.lcx.campus.domain.vo.PageVo;

public interface IDormRoomService extends IService<DormRoom> {

    PageVo<DormRoomVo> pageList(DormRoomQuery query);

    DormRoom getAccessibleRoom(Long roomId);

    boolean addRoom(DormRoom room);

    boolean updateRoom(DormRoom room);

    boolean deleteRooms(Long[] roomIds);
}
