package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.DormConstants;
import com.lcx.campus.domain.dto.DormAssignmentBatchExecuteDto;
import com.lcx.campus.domain.dto.DormAssignmentBatchPrecheckDto;
import com.lcx.campus.domain.dto.DormBedBatchAssignDto;
import com.lcx.campus.domain.po.DormAssignmentBatch;
import com.lcx.campus.domain.po.DormAssignmentBatchBed;
import com.lcx.campus.domain.po.DormAssignmentBatchStudent;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.po.DormBedOccupancy;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.po.Student;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.DormAssignmentBatchQuery;
import com.lcx.campus.domain.query.DormBedAssignmentRecordQuery;
import com.lcx.campus.domain.vo.DormBedAssignmentRecordVo;
import com.lcx.campus.domain.vo.DormAssignmentPrecheckVo;
import com.lcx.campus.domain.vo.DormBedBatchAssignResultVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.dorm.DormDataNotFoundException;
import com.lcx.campus.exception.dorm.DormForbiddenOperationException;
import com.lcx.campus.exception.dorm.DormInvalidRequestException;
import com.lcx.campus.exception.dorm.DormResourceInsufficientException;
import com.lcx.campus.exception.dorm.DormStateException;
import com.lcx.campus.mapper.DormAssignmentBatchMapper;
import com.lcx.campus.mapper.DormAssignmentBatchBedMapper;
import com.lcx.campus.mapper.DormAssignmentBatchStudentMapper;
import com.lcx.campus.mapper.DormBedAssignmentRecordMapper;
import com.lcx.campus.mapper.DormBedMapper;
import com.lcx.campus.mapper.DormBedOccupancyMapper;
import com.lcx.campus.mapper.DormBuildingMapper;
import com.lcx.campus.mapper.DormRoomMapper;
import com.lcx.campus.mapper.StudentMapper;
import com.lcx.campus.mapper.UserMapper;
import com.lcx.campus.service.IDormAssignmentBatchService;
import com.lcx.campus.service.IDormBedService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DormAssignmentBatchServiceImpl extends ServiceImpl<DormAssignmentBatchMapper, DormAssignmentBatch> implements IDormAssignmentBatchService {

    @Resource
    private DormBedMapper dormBedMapper;
    @Resource
    private DormBedOccupancyMapper occupancyMapper;
    @Resource
    private IDormBedService dormBedService;
    @Resource
    private UserMapper userMapper;
    @Resource
    private DormRoomMapper dormRoomMapper;
    @Resource
    private DormBuildingMapper dormBuildingMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private DormAssignmentBatchStudentMapper batchStudentMapper;
    @Resource
    private DormAssignmentBatchBedMapper batchBedMapper;
    @Resource
    private DormBedAssignmentRecordMapper recordMapper;

    @Override
    public PageVo<DormAssignmentBatch> pageBatch(DormAssignmentBatchQuery query) {
        Long tenantId = SecurityUtils.getTenantId();
        Page<DormAssignmentBatch> page = lambdaQuery()
                .eq(tenantId != null, DormAssignmentBatch::getTenantId, tenantId)
                .like(StringUtils.hasText(query.getBatchName()), DormAssignmentBatch::getBatchName, query.getBatchName())
                .page(query.toMpPage());
        return PageVo.of(page);
    }

    @Override
    public DormAssignmentPrecheckVo precheck(DormAssignmentBatchPrecheckDto dto) {
        return buildPrecheck(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DormBedBatchAssignResultVo execute(DormAssignmentBatchExecuteDto dto) {
        DormAssignmentPrecheckVo precheck = buildPrecheck(dto);
        if (!precheck.isCanSubmit()) {
            throw new DormStateException(precheck.getMessage());
        }
        DormAssignmentBatch batch = new DormAssignmentBatch();
        BeanUtils.copyProperties(dto, batch);
        batch.setTenantId(SecurityUtils.getTenantId());
        batch.setBatchNo(DormConstants.ASSIGNMENT_BATCH_NO_PREFIX
                + LocalDateTime.now().toString().replaceAll(DormConstants.ASSIGNMENT_BATCH_NO_TIME_CLEAN_REGEX, "")
                + UUID.randomUUID().toString().substring(0, DormConstants.ASSIGNMENT_BATCH_NO_RANDOM_LENGTH));
        batch.setStudentCount(precheck.getStudentCount());
        batch.setBedCount(precheck.getAvailableBedCount());
        batch.setOperateBy(SecurityUtils.getUsername());
        batch.setOperateTime(LocalDateTime.now());
        batch.setStatus(DormConstants.ASSIGNMENT_BATCH_STATUS_SUCCESS);
        save(batch);
        saveBatchScope(batch.getBatchId(), dto);

        GenderAssignmentPlan plan = buildGenderAssignmentPlan(dto);
        DormBedBatchAssignDto assignDto = new DormBedBatchAssignDto();
        assignDto.setStudentIds(plan.studentIds());
        assignDto.setBedIds(plan.bedIds());
        assignDto.setBatchNo(batch.getBatchNo());
        assignDto.setReason(dto.getReason());
        DormBedBatchAssignResultVo result = dormBedService.batchAssignBed(assignDto);
        batch.setSuccessCount(result.getSuccessCount());
        updateById(batch);
        return result;
    }

    @Override
    public Map<String, Object> detail(Long batchId) {
        DormAssignmentBatch batch = getById(batchId);
        if (batch == null) {
            throw new DormDataNotFoundException("自动分配批次不存在");
        }
        Long tenantId = SecurityUtils.getTenantId();
        if (tenantId != null && !tenantId.equals(batch.getTenantId())) {
            throw new DormForbiddenOperationException("无权查看该批次");
        }
        DormBedAssignmentRecordQuery query = new DormBedAssignmentRecordQuery();
        query.setTenantId(tenantId);
        query.setBatchNo(batch.getBatchNo());
        return Map.of(
                "batch", batch,
                "students", batchStudentMapper.selectList(Wrappers.<DormAssignmentBatchStudent>lambdaQuery()
                        .eq(DormAssignmentBatchStudent::getBatchId, batchId)),
                "beds", batchBedMapper.selectList(Wrappers.<DormAssignmentBatchBed>lambdaQuery()
                        .eq(DormAssignmentBatchBed::getBatchId, batchId)),
                "records", recordMapper.selectRecordList(query)
        );
    }

    @Override
    public List<DormBedAssignmentRecordVo> exportRecords(DormBedAssignmentRecordQuery query) {
        query.setTenantId(SecurityUtils.getTenantId());
        return recordMapper.selectRecordList(query);
    }

    private DormAssignmentPrecheckVo buildPrecheck(DormAssignmentBatchPrecheckDto dto) {
        List<DormBed> freeBeds = dormBedMapper.selectList(Wrappers.<DormBed>lambdaQuery()
                        .in(DormBed::getBedId, dto.getBedIds())
                        .eq(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                        .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL))
                .stream()
                .filter(bed -> occupancyMapper.selectCount(Wrappers.<DormBedOccupancy>lambdaQuery()
                        .eq(DormBedOccupancy::getBedId, bed.getBedId())) == 0)
                .toList();
        List<User> users = userMapper.selectBatchIds(dto.getStudentIds());
        long maleStudentCount = users.stream().filter(user -> DormConstants.USER_SEX_MALE.equals(user.getSex())).count();
        long femaleStudentCount = users.stream().filter(user -> DormConstants.USER_SEX_FEMALE.equals(user.getSex())).count();
        Map<Long, DormRoom> roomMap = freeBeds.isEmpty() ? Map.of()
                : dormRoomMapper.selectBatchIds(freeBeds.stream().map(DormBed::getRoomId).distinct().toList())
                .stream().collect(Collectors.toMap(DormRoom::getRoomId, Function.identity()));
        Map<Long, DormBuilding> buildingMap = roomMap.isEmpty() ? Map.of() : dormBuildingMapper.selectBatchIds(roomMap.values().stream().map(DormRoom::getBuildingId).distinct().toList())
                .stream().collect(Collectors.toMap(DormBuilding::getBuildingId, Function.identity()));
        long maleBedCount = freeBeds.stream().filter(bed -> {
            DormRoom room = roomMap.get(bed.getRoomId());
            DormBuilding building = room == null ? null : buildingMap.get(room.getBuildingId());
            return building != null && DormConstants.BUILDING_GENDER_MALE.equals(building.getBuildingGender());
        }).count();
        long femaleBedCount = freeBeds.stream().filter(bed -> {
            DormRoom room = roomMap.get(bed.getRoomId());
            DormBuilding building = room == null ? null : buildingMap.get(room.getBuildingId());
            return building != null && DormConstants.BUILDING_GENDER_FEMALE.equals(building.getBuildingGender());
        }).count();
        DormAssignmentPrecheckVo vo = new DormAssignmentPrecheckVo();
        vo.setStudentCount(dto.getStudentIds().size());
        vo.setAvailableBedCount(freeBeds.size());
        vo.setMaleStudentCount((int) maleStudentCount);
        vo.setFemaleStudentCount((int) femaleStudentCount);
        vo.setMaleAvailableBedCount((int) maleBedCount);
        vo.setFemaleAvailableBedCount((int) femaleBedCount);
        vo.setCanSubmit(dto.getStudentIds().size() <= freeBeds.size() && maleStudentCount <= maleBedCount && femaleStudentCount <= femaleBedCount);
        vo.setMessage(vo.isCanSubmit() ? "可以提交" : "待分配学生数量、性别或空床位数量不匹配");
        return vo;
    }

    private void saveBatchScope(Long batchId, DormAssignmentBatchPrecheckDto dto) {
        Long tenantId = SecurityUtils.getTenantId();
        List<Student> students = studentMapper.selectBatchIds(dto.getStudentIds());
        Map<Long, Student> studentMap = students.stream().collect(Collectors.toMap(Student::getUserId, Function.identity()));
        dto.getStudentIds().forEach(studentId -> batchStudentMapper.insert(new DormAssignmentBatchStudent()
                .setBatchId(batchId)
                .setTenantId(tenantId)
                .setStudentId(studentId)
                .setStudentIdentityId(studentMap.get(studentId) == null ? null : studentMap.get(studentId).getIdentityId())));
        dto.getBedIds().forEach(bedId -> batchBedMapper.insert(new DormAssignmentBatchBed()
                .setBatchId(batchId)
                .setTenantId(tenantId)
                .setBedId(bedId)));
    }

    private GenderAssignmentPlan buildGenderAssignmentPlan(DormAssignmentBatchPrecheckDto dto) {
        List<User> users = userMapper.selectBatchIds(dto.getStudentIds());
        List<Student> students = studentMapper.selectBatchIds(dto.getStudentIds());
        if (users.size() != dto.getStudentIds().size()) {
            throw new DormDataNotFoundException("待分配学生账号不存在");
        }
        if (students.size() != dto.getStudentIds().size()) {
            throw new DormDataNotFoundException("待分配学生档案不存在");
        }
        Map<Long, Student> studentMap = students.stream().collect(Collectors.toMap(Student::getUserId, Function.identity()));
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getUserId, Function.identity()));
        List<Long> maleStudents = dto.getStudentIds().stream()
                .filter(studentId -> DormConstants.USER_SEX_MALE.equals(userMap.get(studentId).getSex()))
                .sorted(Comparator.comparing(studentId -> studentMap.get(studentId).getMajorId(), Comparator.nullsLast(Long::compareTo)))
                .toList();
        List<Long> femaleStudents = dto.getStudentIds().stream()
                .filter(studentId -> DormConstants.USER_SEX_FEMALE.equals(userMap.get(studentId).getSex()))
                .sorted(Comparator.comparing(studentId -> studentMap.get(studentId).getMajorId(), Comparator.nullsLast(Long::compareTo)))
                .toList();
        if (maleStudents.size() + femaleStudents.size() != dto.getStudentIds().size()) {
            throw new DormInvalidRequestException("待分配学生存在未配置性别的数据");
        }

        List<DormBed> beds = dormBedMapper.selectList(Wrappers.<DormBed>lambdaQuery()
                        .in(DormBed::getBedId, dto.getBedIds())
                        .eq(DormBed::getStatus, DormConstants.BED_STATUS_FREE)
                        .eq(DormBed::getDelFlag, DormConstants.DEL_FLAG_NORMAL))
                .stream()
                .filter(bed -> occupancyMapper.selectCount(Wrappers.<DormBedOccupancy>lambdaQuery()
                        .eq(DormBedOccupancy::getBedId, bed.getBedId())) == 0)
                .sorted(Comparator.comparing(DormBed::getRoomId).thenComparing(DormBed::getBedNo))
                .toList();
        if (beds.isEmpty()) {
            throw new DormResourceInsufficientException("候选范围内没有可用空床位");
        }
        Map<Long, DormRoom> roomMap = dormRoomMapper.selectBatchIds(beds.stream().map(DormBed::getRoomId).distinct().toList())
                .stream().collect(Collectors.toMap(DormRoom::getRoomId, Function.identity()));
        Map<Long, DormBuilding> buildingMap = dormBuildingMapper.selectBatchIds(roomMap.values().stream().map(DormRoom::getBuildingId).distinct().toList())
                .stream().collect(Collectors.toMap(DormBuilding::getBuildingId, Function.identity()));
        List<Long> maleBeds = beds.stream()
                .filter(bed -> DormConstants.BUILDING_GENDER_MALE.equals(buildingMap.get(roomMap.get(bed.getRoomId()).getBuildingId()).getBuildingGender()))
                .map(DormBed::getBedId)
                .toList();
        List<Long> femaleBeds = beds.stream()
                .filter(bed -> DormConstants.BUILDING_GENDER_FEMALE.equals(buildingMap.get(roomMap.get(bed.getRoomId()).getBuildingId()).getBuildingGender()))
                .map(DormBed::getBedId)
                .toList();
        if (maleStudents.size() > maleBeds.size()) {
            throw new DormResourceInsufficientException("男生可用床位不足");
        }
        if (femaleStudents.size() > femaleBeds.size()) {
            throw new DormResourceInsufficientException("女生可用床位不足");
        }
        List<Long> orderedStudents = new ArrayList<>();
        List<Long> orderedBeds = new ArrayList<>();
        orderedStudents.addAll(maleStudents);
        orderedBeds.addAll(maleBeds.subList(0, maleStudents.size()));
        orderedStudents.addAll(femaleStudents);
        orderedBeds.addAll(femaleBeds.subList(0, femaleStudents.size()));
        return new GenderAssignmentPlan(orderedStudents, orderedBeds);
    }

    private record GenderAssignmentPlan(List<Long> studentIds, List<Long> bedIds) {
    }
}
