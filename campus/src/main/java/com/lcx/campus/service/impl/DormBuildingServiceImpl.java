package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.DormConstants;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.query.DormBuildingQuery;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.vo.DormBedVo;
import com.lcx.campus.domain.vo.DormBuildingTreeVo;
import com.lcx.campus.domain.vo.DormFloorVo;
import com.lcx.campus.domain.vo.DormRoomBedTreeVo;
import com.lcx.campus.domain.vo.DormBuildingStatsVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.dorm.DormDataNotFoundException;
import com.lcx.campus.exception.dorm.DormDuplicateDataException;
import com.lcx.campus.exception.dorm.DormForbiddenOperationException;
import com.lcx.campus.exception.dorm.DormInvalidRequestException;
import com.lcx.campus.mapper.DormBedMapper;
import com.lcx.campus.mapper.DormBuildingMapper;
import com.lcx.campus.mapper.DormRoomMapper;
import com.lcx.campus.service.IDeptService;
import com.lcx.campus.service.IDormBuildingService;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DormBuildingServiceImpl extends ServiceImpl<DormBuildingMapper, DormBuilding> implements IDormBuildingService {

    @Resource
    private IDeptService deptService;
    @Resource
    private DormRoomMapper dormRoomMapper;
    @Resource
    private DormBedMapper dormBedMapper;

    @Override
    public PageVo<DormBuilding> pageList(DormBuildingQuery buildingQuery) {
        Long universityId = currentUniversityId();
        if (universityId != 0) {
            buildingQuery.setUniversityId(universityId);
        }
        Page<DormBuilding> queryPage = buildingQuery.toMpPage();
        Page<DormBuilding> resPage = lambdaQuery()
                .eq(buildingQuery.getUniversityId() != null && buildingQuery.getUniversityId() != 0,
                        DormBuilding::getUniversityId, buildingQuery.getUniversityId())
                .like(StringUtils.hasText(buildingQuery.getCampusName()), DormBuilding::getCampusName, buildingQuery.getCampusName())
                .like(StringUtils.hasText(buildingQuery.getBuildingName()), DormBuilding::getBuildingName, buildingQuery.getBuildingName())
                .eq(buildingQuery.getBuildingGender() != null, DormBuilding::getBuildingGender, buildingQuery.getBuildingGender())
                .eq(DormBuilding::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .page(queryPage);
        return PageVo.of(resPage);
    }

    @Override
    public DormBuilding getAccessibleBuilding(Long buildingId) {
        DormBuilding building = getById(buildingId);
        if (building == null || !DormConstants.DEL_FLAG_NORMAL.equals(building.getDelFlag())) {
            throw new DormDataNotFoundException("宿舍楼栋不存在");
        }
        Long universityId = currentUniversityId();
        if (universityId != 0 && !universityId.equals(building.getUniversityId())) {
            throw new DormForbiddenOperationException("无权访问该宿舍楼栋");
        }
        return building;
    }

    @Override
    public boolean addBuilding(DormBuilding building) {
        Long universityId = currentUniversityId();
        if (universityId != 0) {
            building.setUniversityId(universityId);
        }
        if (building.getUniversityId() == null) {
            throw new DormInvalidRequestException("所属高校不能为空");
        }
        assertUniqueBuilding(building);
        building.setDelFlag(DormConstants.DEL_FLAG_NORMAL);
        if (!StringUtils.hasText(building.getStatus())) {
            building.setStatus(DormConstants.STATUS_NORMAL);
        }
        building.setCreateBy(SecurityUtils.getUsername());
        building.setCreateTime(LocalDateTime.now());
        return save(building);
    }

    @Override
    public boolean updateBuilding(DormBuilding building) {
        DormBuilding old = getAccessibleBuilding(building.getBuildingId());
        building.setUniversityId(old.getUniversityId());
        assertUniqueBuilding(building);
        building.setUpdateBy(SecurityUtils.getUsername());
        building.setUpdateTime(LocalDateTime.now());
        return updateById(building);
    }

    @Override
    public DormBuildingStatsVo getBuildingStats(Long buildingId) {
        DormBuilding building = getAccessibleBuilding(buildingId);
        List<Long> roomIds = dormRoomMapper.selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormRoom>lambdaQuery()
                        .select(DormRoom::getRoomId)
                        .eq(DormRoom::getBuildingId, buildingId)
                        .eq(DormRoom::getDelFlag, DormConstants.DEL_FLAG_NORMAL))
                .stream().map(DormRoom::getRoomId).toList();
        long roomCount = roomIds.size();
        long total = 0;
        long free = 0;
        long occupied = 0;
        long locked = 0;
        if (!roomIds.isEmpty()) {
            total = dormBedMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormBed>lambdaQuery()
                    .in(DormBed::getRoomId, roomIds)
                    .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
            free = dormBedMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormBed>lambdaQuery()
                    .in(DormBed::getRoomId, roomIds)
                    .eq(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                    .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
            occupied = dormBedMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormBed>lambdaQuery()
                    .in(DormBed::getRoomId, roomIds)
                    .eq(DormBed::getStatus, DormConstants.BED_STATUS_OCCUPIED)
                    .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
            locked = dormBedMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormBed>lambdaQuery()
                    .in(DormBed::getRoomId, roomIds)
                    .eq(DormBed::getStatus, DormConstants.BED_STATUS_LOCKED)
                    .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
        }
        DormBuildingStatsVo vo = new DormBuildingStatsVo();
        vo.setBuildingId(building.getBuildingId());
        vo.setBuildingName(building.getBuildingName());
        vo.setRoomCount(roomCount);
        vo.setTotalBedCount(total);
        vo.setFreeBedCount(free);
        vo.setOccupiedBedCount(occupied);
        vo.setLockedBedCount(locked);
        vo.setOccupancyRate(total == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(occupied).multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP));
        return vo;
    }

    @Override
    public DormBuildingTreeVo getBuildingTree(Long buildingId) {
        DormBuilding building = getAccessibleBuilding(buildingId);
        List<DormRoom> rooms = dormRoomMapper.selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormRoom>lambdaQuery()
                .eq(DormRoom::getBuildingId, buildingId)
                .eq(DormRoom::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .orderByAsc(DormRoom::getFloorNum, DormRoom::getRoomNo));
        DormBedQuery bedQuery = new DormBedQuery();
        bedQuery.setBuildingId(buildingId);
        bedQuery.setPageNo(1);
        bedQuery.setPageSize(Math.max(1, rooms.size() * 12));
        List<DormBedVo> beds = dormBedMapper.selectBedPage(bedQuery.toMpPage(), bedQuery).getRecords();
        Map<Long, List<DormBedVo>> bedMap = beds.stream().collect(Collectors.groupingBy(DormBedVo::getRoomId));
        Map<Integer, List<DormRoom>> floorMap = rooms.stream().collect(Collectors.groupingBy(DormRoom::getFloorNum));
        DormBuildingTreeVo tree = new DormBuildingTreeVo();
        tree.setBuilding(building);
        floorMap.keySet().stream().sorted().forEach(floorNum -> {
            DormFloorVo floorVo = new DormFloorVo();
            floorVo.setFloorNum(floorNum);
            floorMap.get(floorNum).forEach(room -> {
                DormRoomBedTreeVo roomVo = new DormRoomBedTreeVo();
                roomVo.setRoom(room);
                roomVo.setBeds(bedMap.getOrDefault(room.getRoomId(), List.of()));
                floorVo.getRooms().add(roomVo);
            });
            tree.getFloors().add(floorVo);
        });
        return tree;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBuildings(Long[] buildingIds) {
        for (Long buildingId : buildingIds) {
            getAccessibleBuilding(buildingId);
            Long roomCount = dormRoomMapper.selectCount(com.baomidou.mybatisplus.core.toolkit.Wrappers.<DormRoom>lambdaQuery()
                    .eq(DormRoom::getBuildingId, buildingId)
                    .eq(DormRoom::getDelFlag, DormConstants.DEL_FLAG_NORMAL));
            if (roomCount > 0) {
                throw new DormForbiddenOperationException("楼栋下存在房间，请先处理房间");
            }
        }
        boolean updated = lambdaUpdate()
                .in(DormBuilding::getBuildingId, Arrays.asList(buildingIds))
                .set(DormBuilding::getDelFlag, DormConstants.DEL_FLAG_DELETED)
                .set(DormBuilding::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBuilding::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new DormInvalidRequestException("删除失败");
        }
        return true;
    }

    private void assertUniqueBuilding(DormBuilding building) {
        DormBuilding exist = lambdaQuery()
                .eq(DormBuilding::getUniversityId, building.getUniversityId())
                .eq(StringUtils.hasText(building.getCampusName()), DormBuilding::getCampusName, building.getCampusName())
                .eq(DormBuilding::getBuildingName, building.getBuildingName())
                .eq(DormBuilding::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .ne(building.getBuildingId() != null, DormBuilding::getBuildingId, building.getBuildingId())
                .one();
        if (exist != null) {
            throw new DormDuplicateDataException("同一校区下楼栋名称已存在");
        }
    }

    private Long currentUniversityId() {
        return deptService.getUniversityIdByUserId(SecurityUtils.getUserId());
    }
}
