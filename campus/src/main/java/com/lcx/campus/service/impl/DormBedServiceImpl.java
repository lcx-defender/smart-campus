package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.DormConstants;
import com.lcx.campus.constant.SqlConstants;
import com.lcx.campus.domain.dto.DormBedAssignDto;
import com.lcx.campus.domain.dto.DormBedBatchAssignDto;
import com.lcx.campus.domain.dto.DormBedChangeDto;
import com.lcx.campus.domain.dto.DormBedCheckoutDto;
import com.lcx.campus.domain.dto.DormBedGenerateDto;
import com.lcx.campus.domain.dto.DormBedOpenSelfSelectDto;
import com.lcx.campus.domain.dto.DormBedSelfSelectDto;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.po.DormBedAssignmentRecord;
import com.lcx.campus.domain.po.DormBedOccupancy;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.po.DormSelfSelectRule;
import com.lcx.campus.domain.po.DormSelfSelectRuleBuilding;
import com.lcx.campus.domain.po.DormSelfSelectRuleRoom;
import com.lcx.campus.domain.po.Student;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.vo.DormBedAssignmentRecordVo;
import com.lcx.campus.domain.vo.DormBedBatchAssignResultVo;
import com.lcx.campus.domain.vo.DormBedVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.dorm.DormDataNotFoundException;
import com.lcx.campus.exception.dorm.DormDuplicateDataException;
import com.lcx.campus.exception.dorm.DormForbiddenOperationException;
import com.lcx.campus.exception.dorm.DormInvalidRequestException;
import com.lcx.campus.exception.dorm.DormResourceInsufficientException;
import com.lcx.campus.exception.dorm.DormStateException;
import com.lcx.campus.mapper.DormBedAssignmentRecordMapper;
import com.lcx.campus.mapper.DormBedMapper;
import com.lcx.campus.mapper.DormBedOccupancyMapper;
import com.lcx.campus.mapper.DormSelfSelectRuleBuildingMapper;
import com.lcx.campus.mapper.DormSelfSelectRuleMapper;
import com.lcx.campus.mapper.DormSelfSelectRuleRoomMapper;
import com.lcx.campus.service.IDeptService;
import com.lcx.campus.service.IDormBedService;
import com.lcx.campus.service.IDormBuildingService;
import com.lcx.campus.service.IDormRoomService;
import com.lcx.campus.service.IStudentService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DormBedServiceImpl extends ServiceImpl<DormBedMapper, DormBed> implements IDormBedService {

    @Resource
    private IDeptService deptService;
    @Resource
    private IDormRoomService dormRoomService;
    @Resource
    private IDormBuildingService dormBuildingService;
    @Resource
    private IStudentService studentService;
    @Resource
    private IUserService userService;
    @Resource
    private DormBedAssignmentRecordMapper recordMapper;
    @Resource
    private DormBedOccupancyMapper occupancyMapper;
    @Resource
    private DormSelfSelectRuleMapper selfSelectRuleMapper;
    @Resource
    private DormSelfSelectRuleBuildingMapper ruleBuildingMapper;
    @Resource
    private DormSelfSelectRuleRoomMapper ruleRoomMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public PageVo<DormBedVo> pageList(DormBedQuery query) {
        applyUniversityScope(query);
        Page<DormBedVo> page = query.toMpPage();
        return PageVo.of(baseMapper.selectBedPage(page, query));
    }

    @Override
    public PageVo<DormBedVo> selfSelectPage(DormBedQuery query) {
        Student student = currentStudent();
        SelfSelectScope scope = resolveSelfSelectScope(student);
        if (scope.ruleIds().isEmpty()) {
            Page<DormBedVo> emptyPage = query.toMpPage();
            emptyPage.setRecords(List.of());
            emptyPage.setTotal(0);
            return PageVo.of(emptyPage);
        }
        query.setUniversityId(student.getUniversityId());
        Page<DormBedVo> page = query.toMpPage();
        return PageVo.of(baseMapper.selectSelfSelectableBedPage(page, query, scope.fullBuildingIds(), scope.roomIds()));
    }

    @Override
    public DormBed getAccessibleBed(Long bedId) {
        DormBed bed = getById(bedId);
        if (bed == null || !DormConstants.DEL_FLAG_NORMAL.equals(bed.getDelFlag())) {
            throw new DormDataNotFoundException("床位不存在");
        }
        dormRoomService.getAccessibleRoom(bed.getRoomId());
        return bed;
    }

    @Override
    public boolean addBed(DormBed bed) {
        validateBedForSave(bed, false);
        bed.setStudentId(null);
        bed.setDelFlag(DormConstants.DEL_FLAG_NORMAL);
        if (!StringUtils.hasText(bed.getStatus())) {
            bed.setStatus(DormConstants.BED_STATUS_FREE);
        }
        if (!StringUtils.hasText(bed.getSelfSelectEnabled())) {
            bed.setSelfSelectEnabled(DormConstants.SELF_SELECT_DISABLED);
        }
        bed.setCreateBy(SecurityUtils.getUsername());
        bed.setCreateTime(LocalDateTime.now());
        return save(bed);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer batchGenerate(DormBedGenerateDto dto) {
        DormRoom room = dormRoomService.getAccessibleRoom(dto.getRoomId());
        if (!DormConstants.STATUS_NORMAL.equals(room.getStatus())) {
            throw new DormStateException("房间状态不可用");
        }
        if (room.getRoomType() == null || room.getRoomType() <= 0) {
            throw new DormInvalidRequestException("房间容量配置非法");
        }
        Set<Integer> exists = lambdaQuery()
                .select(DormBed::getBedNo)
                .eq(DormBed::getRoomId, room.getRoomId())
                .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .list().stream().map(DormBed::getBedNo).collect(Collectors.toSet());
        List<DormBed> beds = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 1; i <= room.getRoomType(); i++) {
            if (exists.contains(i)) {
                continue;
            }
            beds.add(new DormBed()
                    .setRoomId(room.getRoomId())
                    .setBedNo(i)
                    .setStatus(DormConstants.BED_STATUS_FREE)
                    .setSelfSelectEnabled(DormConstants.SELF_SELECT_DISABLED)
                    .setDelFlag(DormConstants.DEL_FLAG_NORMAL)
                    .setCreateBy(SecurityUtils.getUsername())
                    .setCreateTime(now));
        }
        return beds.isEmpty() ? 0 : (saveBatch(beds) ? beds.size() : 0);
    }

    @Override
    public boolean updateBed(DormBed bed) {
        DormBed old = getAccessibleBed(bed.getBedId());
        validateBedForSave(bed, true);
        if (hasOccupancyByBedId(bed.getBedId()) && StringUtils.hasText(bed.getStatus())
                && !bed.getStatus().equals(old.getStatus())) {
            throw new DormStateException("已入住床位不允许修改床位状态");
        }
        bed.setStudentId(null);
        bed.setUpdateBy(SecurityUtils.getUsername());
        bed.setUpdateTime(LocalDateTime.now());
        return updateById(bed);
    }

    @Override
    public boolean lockBed(Long bedId) {
        getAccessibleBed(bedId);
        if (hasOccupancyByBedId(bedId)) {
            throw new DormStateException("已入住床位不可锁定");
        }
        return updateBedStatus(bedId, DormConstants.BED_STATUS_LOCKED, DormConstants.BED_STATUS_FREE);
    }

    @Override
    public boolean unlockBed(Long bedId) {
        getAccessibleBed(bedId);
        if (hasOccupancyByBedId(bedId)) {
            throw new DormStateException("已入住床位不可解锁为空闲");
        }
        return updateBedStatus(bedId, DormConstants.BED_STATUS_FREE, DormConstants.BED_STATUS_LOCKED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBeds(Long[] bedIds) {
        for (Long bedId : bedIds) {
            getAccessibleBed(bedId);
            if (hasOccupancyByBedId(bedId)) {
                throw new DormStateException("床位已入住，不能删除");
            }
        }
        boolean updated = lambdaUpdate()
                .in(DormBed::getBedId, Arrays.asList(bedIds))
                .set(DormBed::getDelFlag, DormConstants.DEL_FLAG_DELETED)
                .set(DormBed::getSelfSelectEnabled, DormConstants.SELF_SELECT_DISABLED)
                .set(DormBed::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBed::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new DormStateException("删除失败");
        }
        return true;
    }

    @Override
    public boolean openSelfSelect(DormBedOpenSelfSelectDto dto) {
        validateSelfSelectBeds(dto.getBedIds());
        return lambdaUpdate()
                .in(DormBed::getBedId, dto.getBedIds())
                .eq(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                .set(DormBed::getSelfSelectEnabled, DormConstants.SELF_SELECT_ENABLED)
                .set(DormBed::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBed::getUpdateTime, LocalDateTime.now())
                .update();
    }

    @Override
    public boolean closeSelfSelect(DormBedOpenSelfSelectDto dto) {
        if (CollectionUtils.isEmpty(dto.getBedIds())) {
            throw new DormInvalidRequestException("床位ID不能为空");
        }
        return lambdaUpdate()
                .in(DormBed::getBedId, dto.getBedIds())
                .set(DormBed::getSelfSelectEnabled, DormConstants.SELF_SELECT_DISABLED)
                .set(DormBed::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBed::getUpdateTime, LocalDateTime.now())
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignBed(DormBedAssignDto dto) {
        AssignmentContext context = validateAssignable(dto.getStudentId(), dto.getBedId(), false);
        occupyBed(context, DormConstants.OPERATE_ASSIGN, dto.getReason());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean selfSelectBed(DormBedSelfSelectDto dto) {
        String lockKey = "dorm:self-select:bed:" + dto.getBedId();
        Boolean locked = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, SecurityUtils.getUsername(), Duration.ofSeconds(10));
        if (!Boolean.TRUE.equals(locked)) {
            throw new DormStateException("该床位正在被选择，请稍后重试");
        }
        try {
            return doSelfSelectBed(dto);
        } finally {
            stringRedisTemplate.delete(lockKey);
        }
    }

    private boolean doSelfSelectBed(DormBedSelfSelectDto dto) {
        Long studentId = SecurityUtils.getUserId();
        DormBed bed = getAccessibleBed(dto.getBedId());
        if (!DormConstants.SELF_SELECT_ENABLED.equals(bed.getSelfSelectEnabled())) {
            throw new DormStateException("床位不在开放自选范围内");
        }
        Student student = currentStudent();
        SelfSelectScope scope = resolveSelfSelectScope(student);
        DormRoom selfSelectRoom = dormRoomService.getAccessibleRoom(bed.getRoomId());
        if (!scope.contains(bed.getRoomId(), selfSelectRoom.getBuildingId())) {
            throw new DormStateException("床位不在当前自选规则范围内");
        }
        AssignmentContext context = validateAssignable(studentId, dto.getBedId(), false);
        occupyBed(context, DormConstants.OPERATE_SELF_SELECT, null);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DormBedBatchAssignResultVo batchAssignBed(DormBedBatchAssignDto dto) {
        DormBedBatchAssignResultVo result = new DormBedBatchAssignResultVo();
        List<DormBed> beds = lambdaQuery()
                .in(DormBed::getBedId, dto.getBedIds())
                .eq(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .list().stream()
                .filter(bed -> !hasOccupancyByBedId(bed.getBedId()))
                .sorted(Comparator.comparing(DormBed::getRoomId).thenComparing(DormBed::getBedNo))
                .toList();
        if (dto.getStudentIds().size() > beds.size()) {
            throw new DormResourceInsufficientException("待分配学生数量大于可用空床位数量");
        }
        int index = 0;
        for (Long studentId : dto.getStudentIds()) {
            AssignmentContext context = validateAssignable(studentId, beds.get(index++).getBedId(), false);
            occupyBed(context, DormConstants.OPERATE_BATCH_ASSIGN, dto.getReason(), null, dto.getBatchNo());
            result.addSuccess(studentId, context.bed().getBedId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkoutBed(DormBedCheckoutDto dto) {
        DormBedOccupancy occupancy = getStudentCurrentOccupancy(dto.getStudentId());
        releaseBed(occupancy);
        saveRecord(dto.getStudentId(), occupancy.getStudentIdentityId(), occupancy.getTenantId(),
                DormConstants.OPERATE_CHECKOUT, occupancy.getBedId(), null, dto.getReason(), null);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeBed(DormBedChangeDto dto) {
        DormBedOccupancy current = getStudentCurrentOccupancy(dto.getStudentId());
        AssignmentContext context = validateAssignable(dto.getStudentId(), dto.getTargetBedId(), true);
        releaseBed(current);
        occupyBed(context, DormConstants.OPERATE_CHANGE, dto.getReason(), current.getBedId());
        return true;
    }

    @Override
    public PageVo<DormBedAssignmentRecordVo> recordPage(DormBedAssignmentRecordQuery query) {
        query.setTenantId(SecurityUtils.getTenantId());
        Page<DormBedAssignmentRecordVo> page = query.toMpPage();
        return PageVo.of(recordMapper.selectRecordPage(page, query));
    }

    private void validateBedForSave(DormBed bed, boolean update) {
        if (bed.getRoomId() == null) {
            throw new DormInvalidRequestException("所属房间不能为空");
        }
        if (bed.getBedNo() == null || bed.getBedNo() <= 0) {
            throw new DormInvalidRequestException("床位号必须大于0");
        }
        DormRoom room = dormRoomService.getAccessibleRoom(bed.getRoomId());
        if (!DormConstants.STATUS_NORMAL.equals(room.getStatus())) {
            throw new DormStateException("房间状态不可用");
        }
        DormBed exist = lambdaQuery()
                .eq(DormBed::getRoomId, bed.getRoomId())
                .eq(DormBed::getBedNo, bed.getBedNo())
                .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL)
                .ne(update && bed.getBedId() != null, DormBed::getBedId, bed.getBedId())
                .one();
        if (exist != null) {
            throw new DormDuplicateDataException("同一房间下床位号已存在");
        }
    }

    private AssignmentContext validateAssignable(Long studentId, Long bedId, boolean allowStudentHasBed) {
        Student student = studentService.getById(studentId);
        if (student == null) {
            throw new DormDataNotFoundException("学生不存在");
        }
        Long universityId = currentUniversityId();
        if (universityId != null && universityId != 0 && !universityId.equals(student.getUniversityId())) {
            throw new DormForbiddenOperationException("无权操作该学生");
        }
        if (!allowStudentHasBed && getStudentCurrentOccupancyOrNull(studentId) != null) {
            throw new DormStateException("该学生已有床位");
        }
        DormBed bed = getAccessibleBed(bedId);
        if (!DormConstants.BED_STATUS_FREE.equals(bed.getStatus()) || hasOccupancyByBedId(bedId)) {
            throw new DormStateException("床位不可用");
        }
        DormRoom room = dormRoomService.getAccessibleRoom(bed.getRoomId());
        DormBuilding building = dormBuildingService.getAccessibleBuilding(room.getBuildingId());
        validateGender(studentId, building);
        return new AssignmentContext(student, bed, room, building);
    }

    private void validateGender(Long studentId, DormBuilding building) {
        if (DormConstants.BUILDING_GENDER_UNSET.equals(building.getBuildingGender())) {
            throw new DormInvalidRequestException("楼栋性别未配置");
        }
        User user = userService.getById(studentId);
        if (user == null || !StringUtils.hasText(user.getSex())) {
            throw new DormInvalidRequestException("学生性别未配置");
        }
        if (DormConstants.BUILDING_GENDER_MALE.equals(building.getBuildingGender())
                && !DormConstants.USER_SEX_MALE.equals(user.getSex())) {
            throw new DormStateException("性别限制不匹配");
        }
        if (DormConstants.BUILDING_GENDER_FEMALE.equals(building.getBuildingGender())
                && !DormConstants.USER_SEX_FEMALE.equals(user.getSex())) {
            throw new DormStateException("性别限制不匹配");
        }
    }

    private void occupyBed(AssignmentContext context, Integer operateType, String reason) {
        occupyBed(context, operateType, reason, null);
    }

    private void occupyBed(AssignmentContext context, Integer operateType, String reason, Long fromBedId) {
        occupyBed(context, operateType, reason, fromBedId, null);
    }

    private void occupyBed(AssignmentContext context, Integer operateType, String reason, Long fromBedId, String batchNo) {
        boolean updated = lambdaUpdate()
                .eq(DormBed::getBedId, context.bed().getBedId())
                .eq(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                .set(DormBed::getStatus, DormConstants.BED_STATUS_OCCUPIED)
                .set(DormBed::getSelfSelectEnabled, DormConstants.SELF_SELECT_DISABLED)
                .set(DormBed::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBed::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new DormStateException("床位状态已变化，请刷新后重试");
        }
        DormBedOccupancy occupancy = new DormBedOccupancy()
                .setTenantId(context.student().getUniversityId())
                .setBedId(context.bed().getBedId())
                .setStudentIdentityId(context.student().getIdentityId())
                .setStudentUserId(context.student().getUserId())
                .setCheckInTime(LocalDateTime.now())
                .setSourceType(String.valueOf(operateType))
                .setCreateBy(SecurityUtils.getUsername())
                .setCreateTime(LocalDateTime.now());
        occupancyMapper.insert(occupancy);
        saveRecord(context.student().getUserId(), context.student().getIdentityId(), context.student().getUniversityId(),
                operateType, fromBedId, context.bed().getBedId(), reason, batchNo);
    }

    private void releaseBed(DormBedOccupancy occupancy) {
        int deleted = occupancyMapper.delete(Wrappers.<DormBedOccupancy>lambdaQuery()
                .eq(DormBedOccupancy::getOccupancyId, occupancy.getOccupancyId()));
        boolean released = lambdaUpdate()
                .eq(DormBed::getBedId, occupancy.getBedId())
                .eq(DormBed::getStatus, DormConstants.BED_STATUS_OCCUPIED)
                .set(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                .set(DormBed::getSelfSelectEnabled, DormConstants.SELF_SELECT_DISABLED)
                .set(DormBed::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBed::getUpdateTime, LocalDateTime.now())
                .update();
        if (deleted <= 0 || !released) {
            throw new DormStateException("床位释放失败，请刷新后重试");
        }
    }

    private boolean updateBedStatus(Long bedId, String targetStatus, String expectedStatus) {
        return lambdaUpdate()
                .eq(DormBed::getBedId, bedId)
                .eq(DormBed::getStatus, expectedStatus)
                .set(DormBed::getStatus, targetStatus)
                .set(DormBed::getSelfSelectEnabled, DormConstants.SELF_SELECT_DISABLED)
                .set(DormBed::getUpdateBy, SecurityUtils.getUsername())
                .set(DormBed::getUpdateTime, LocalDateTime.now())
                .update();
    }

    private boolean hasOccupancyByBedId(Long bedId) {
        return occupancyMapper.selectCount(Wrappers.<DormBedOccupancy>lambdaQuery()
                .eq(DormBedOccupancy::getBedId, bedId)) > 0;
    }

    private DormBedOccupancy getStudentCurrentOccupancy(Long studentId) {
        DormBedOccupancy occupancy = getStudentCurrentOccupancyOrNull(studentId);
        if (occupancy == null) {
            throw new DormStateException("该学生未入住");
        }
        return occupancy;
    }

    private DormBedOccupancy getStudentCurrentOccupancyOrNull(Long studentId) {
        return occupancyMapper.selectOne(Wrappers.<DormBedOccupancy>lambdaQuery()
                .eq(DormBedOccupancy::getStudentUserId, studentId)
                .last(SqlConstants.LIMIT_ONE));
    }

    private void saveRecord(Long studentId, Long studentIdentityId, Long tenantId, Integer type,
                            Long fromBedId, Long toBedId, String reason) {
        saveRecord(studentId, studentIdentityId, tenantId, type, fromBedId, toBedId, reason, null);
    }

    private void saveRecord(Long studentId, Long studentIdentityId, Long tenantId, Integer type,
                            Long fromBedId, Long toBedId, String reason, String batchNo) {
        DormBedAssignmentRecord record = new DormBedAssignmentRecord()
                .setStudentId(studentId)
                .setStudentIdentityId(studentIdentityId)
                .setTenantId(tenantId)
                .setOperateType(type)
                .setBatchNo(batchNo)
                .setFromBedId(fromBedId)
                .setToBedId(toBedId)
                .setReason(reason)
                .setOperateBy(SecurityUtils.getUsername())
                .setOperateTime(LocalDateTime.now());
        recordMapper.insert(record);
    }

    private void validateSelfSelectBeds(List<Long> bedIds) {
        if (CollectionUtils.isEmpty(bedIds)) {
            throw new DormInvalidRequestException("床位ID不能为空");
        }
        for (Long bedId : bedIds) {
            DormBed bed = getAccessibleBed(bedId);
            if (!DormConstants.BED_STATUS_FREE.equals(bed.getStatus()) || hasOccupancyByBedId(bedId)) {
                throw new DormStateException("仅空闲床位可开放自选");
            }
        }
    }

    private void applyUniversityScope(DormBedQuery query) {
        Long universityId = currentUniversityId();
        if (universityId != null && universityId != 0) {
            query.setUniversityId(universityId);
        }
    }

    private Long currentUniversityId() {
        Long tenantId = SecurityUtils.getTenantId();
        if (tenantId != null) {
            return tenantId;
        }
        return deptService.getUniversityIdByUserId(SecurityUtils.getUserId());
    }

    private Student currentStudent() {
        Student student = studentService.getById(SecurityUtils.getUserId());
        if (student == null) {
            throw new DormForbiddenOperationException("当前账号不是学生身份");
        }
        if (getStudentCurrentOccupancyOrNull(student.getUserId()) != null) {
            throw new DormStateException("当前学生已有宿舍");
        }
        return student;
    }

    private SelfSelectScope resolveSelfSelectScope(Student student) {
        LocalDateTime now = LocalDateTime.now();
        List<DormSelfSelectRule> rules = selfSelectRuleMapper.selectList(Wrappers.<DormSelfSelectRule>lambdaQuery()
                .eq(DormSelfSelectRule::getTenantId, student.getUniversityId())
                .eq(DormSelfSelectRule::getGrade, student.getCurrentGrade())
                .eq(DormSelfSelectRule::getInstituteId, student.getInstituteId())
                .eq(DormSelfSelectRule::getMajorId, student.getMajorId())
                .le(DormSelfSelectRule::getStartTime, now)
                .ge(DormSelfSelectRule::getEndTime, now));
        List<Long> ruleIds = rules.stream().map(DormSelfSelectRule::getRuleId).toList();
        if (ruleIds.isEmpty()) {
            return new SelfSelectScope(List.of(), List.of(), List.of());
        }
        List<Long> roomIds = ruleRoomMapper.selectList(Wrappers.<DormSelfSelectRuleRoom>lambdaQuery()
                        .in(DormSelfSelectRuleRoom::getRuleId, ruleIds))
                .stream().map(DormSelfSelectRuleRoom::getRoomId).distinct().toList();
        List<Long> roomScopedBuildingIds = dormRoomService.listByIds(roomIds)
                .stream().map(DormRoom::getBuildingId).distinct().toList();
        List<Long> fullBuildingIds = ruleBuildingMapper.selectList(Wrappers.<DormSelfSelectRuleBuilding>lambdaQuery()
                        .in(DormSelfSelectRuleBuilding::getRuleId, ruleIds))
                .stream().map(DormSelfSelectRuleBuilding::getBuildingId)
                .filter(buildingId -> !roomScopedBuildingIds.contains(buildingId))
                .distinct().toList();
        return new SelfSelectScope(ruleIds, fullBuildingIds, roomIds);
    }

    private record AssignmentContext(Student student, DormBed bed, DormRoom room, DormBuilding building) {
    }

    private record SelfSelectScope(List<Long> ruleIds, List<Long> fullBuildingIds, List<Long> roomIds) {
        boolean contains(Long roomId, Long buildingId) {
            return roomIds.contains(roomId) || fullBuildingIds.contains(buildingId);
        }
    }
}
