package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.DormConstants;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.query.DormRoomQuery;
import com.lcx.campus.domain.vo.DormRoomVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.dorm.DormDataNotFoundException;
import com.lcx.campus.exception.dorm.DormDuplicateDataException;
import com.lcx.campus.exception.dorm.DormForbiddenOperationException;
import com.lcx.campus.exception.dorm.DormInvalidRequestException;
import com.lcx.campus.exception.dorm.DormStateException;
import com.lcx.campus.mapper.DormBedMapper;
import com.lcx.campus.mapper.DormRoomMapper;
import com.lcx.campus.service.IDormBuildingService;
import com.lcx.campus.service.IDormRoomService;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
public class DormRoomServiceImpl extends ServiceImpl<DormRoomMapper, DormRoom> implements IDormRoomService {

    @Resource
    private IDormBuildingService dormBuildingService;
    @Resource
    private DormBedMapper dormBedMapper;

    @Override
    public PageVo<DormRoomVo> pageList(DormRoomQuery query) {
        Page<DormRoomVo> page = query.toMpPage();
        return PageVo.of(baseMapper.selectRoomPage(page, query));
    }

    @Override
    public DormRoom getAccessibleRoom(Long roomId) {
        DormRoom room = getById(roomId);
        if (room == null || !DormConstants.DEL_FLAG_NORMAL.equals(room.getDelFlag())) {
            throw new DormDataNotFoundException("宿舍房间不存在");
        }
        dormBuildingService.getAccessibleBuilding(room.getBuildingId());
        return room;
    }

    @Override
    public boolean addRoom(DormRoom room) {
        validateRoom(room, false);
        room.setDelFlag(DormConstants.DEL_FLAG_NORMAL);
        if (!StringUtils.hasText(room.getStatus())) {
            room.setStatus(DormConstants.STATUS_NORMAL);
        }
        room.setCreateBy(SecurityUtils.getUsername());
        room.setCreateTime(LocalDateTime.now());
        return save(room);
    }

    @Override
    public boolean updateRoom(DormRoom room) {
        DormRoom old = getAccessibleRoom(room.getRoomId());
        if (room.getBuildingId() == null) {
            room.setBuildingId(old.getBuildingId());
        }
        validateRoom(room, true);
        if (DormConstants.STATUS_MAINTENANCE.equals(room.getStatus())) {
            Long occupiedCount = dormBedMapper.selectCount(Wrappers.<DormBed>lambdaQuery()
                    .eq(DormBed::getRoomId, room.getRoomId())
                    .eq(DormBed::getStatus, DormConstants.BED_STATUS_OCCUPIED)
                    .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
            if (occupiedCount > 0) {
                throw new DormStateException("房间内存在已入住学生，请先调宿");
            }
        }
        room.setUpdateBy(SecurityUtils.getUsername());
        room.setUpdateTime(LocalDateTime.now());
        return updateById(room);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRooms(Long[] roomIds) {
        for (Long roomId : roomIds) {
            getAccessibleRoom(roomId);
            Long bedCount = dormBedMapper.selectCount(Wrappers.<DormBed>lambdaQuery()
                    .eq(DormBed::getRoomId, roomId)
                    .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
            if (bedCount > 0) {
                throw new DormForbiddenOperationException("房间下存在床位，请先处理床位");
            }
        }
        boolean updated = lambdaUpdate()
                .in(DormRoom::getRoomId, Arrays.asList(roomIds))
                .set(DormRoom::getDelFlag, DormConstants.DEL_FLAG_DELETED)
                .set(DormRoom::getUpdateBy, SecurityUtils.getUsername())
                .set(DormRoom::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new DormInvalidRequestException("删除失败");
        }
        return true;
    }

    private void validateRoom(DormRoom room, boolean update) {
        if (room.getBuildingId() == null) {
            throw new DormInvalidRequestException("所属楼栋不能为空");
        }
        if (!StringUtils.hasText(room.getRoomNo())) {
            throw new DormInvalidRequestException("房间号不能为空");
        }
        if (room.getFloorNum() == null || room.getFloorNum() <= 0) {
            throw new DormInvalidRequestException("楼层必须大于0");
        }
        if (room.getRoomType() == null || room.getRoomType() <= 0) {
            throw new DormInvalidRequestException("房间容量必须大于0");
        }
        DormBuilding building = dormBuildingService.getAccessibleBuilding(room.getBuildingId());
        if (!DormConstants.STATUS_NORMAL.equals(building.getStatus())) {
            throw new DormStateException("楼栋状态不可用");
        }
        if (building.getTotalFloors() != null && room.getFloorNum() > building.getTotalFloors()) {
            throw new DormInvalidRequestException("楼层不能超过楼栋总层数");
        }
        DormRoom exist = lambdaQuery()
                .eq(DormRoom::getBuildingId, room.getBuildingId())
                .eq(DormRoom::getRoomNo, room.getRoomNo())
                .eq(DormRoom::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .ne(update && room.getRoomId() != null, DormRoom::getRoomId, room.getRoomId())
                .one();
        if (exist != null) {
            throw new DormDuplicateDataException("同一楼栋下房间号已存在");
        }
    }
}
