package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.constant.Constants;
import com.lcx.campus.domain.po.Dept;
import com.lcx.campus.domain.po.Staff;
import com.lcx.campus.domain.po.Student;
import com.lcx.campus.domain.po.Teacher;
import com.lcx.campus.domain.vo.TreeSelect;
import com.lcx.campus.enums.DeptLevel;
import com.lcx.campus.enums.DeptStatus;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.exception.common.DuplicateDataException;
import com.lcx.campus.exception.common.ForbiddenOperationException;
import com.lcx.campus.exception.common.InvalidRequestException;
import com.lcx.campus.mapper.DeptMapper;
import com.lcx.campus.mapper.StaffMapper;
import com.lcx.campus.mapper.StudentMapper;
import com.lcx.campus.mapper.TeacherMapper;
import com.lcx.campus.service.IDeptService;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 部门与院校服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
@Slf4j
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements IDeptService {

    private static final long ROOT_DEPT_ID = 0L;
    private static final long NO_UNIVERSITY_ID = 0L;

    @Resource
    private DeptMapper deptMapper;

    @Resource
    private TeacherMapper teacherMapper;

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private StaffMapper staffMapper;

    @Override
    public Long getDeptIdByUserId(Long userId) {
        String userType = SecurityUtils.getCurrentUserType();
        if (userType.equals(UserType.TEACHER.getCode())) {
            return teacherMapper.selectDeptIdByUserId(userId);
        } else if (userType.equals(UserType.STUDENT.getCode())) {
            return studentMapper.selectClassByUserId(userId);
        }
        return null;
    }

    @Override
    public Long getUniversityIdByUserId(Long userId) {
        String userType = SecurityUtils.getCurrentUserType();
        if (userType.equals(UserType.TEACHER.getCode())) {
            Teacher teacher = teacherMapper.selectById(userId);
            Long deptId = teacher.getDeptId();
            Dept dept = deptMapper.selectById(deptId);
            while (dept.getLevel().equals(DeptLevel.UNIVERSITY.getLevel())) {
                deptId = dept.getParentId();
                dept = deptMapper.selectById(deptId);
            }
            return deptId;
        } else if (userType.equals(UserType.STUDENT.getCode())) {
            return studentMapper.selectById(userId).getUniversityId();
        }
        return NO_UNIVERSITY_ID;
    }

    @Override
    public boolean isParentDept(Long deptId1, Long deptId2) {
        Dept dept = getById(deptId2);
        if (dept == null || dept.getParentId() == null || dept.getParentId() == ROOT_DEPT_ID) {
            return false;
        }
        if (Objects.equals(deptId1, deptId2) || dept.getParentId().equals(deptId1)) {
            return true;
        }
        return isParentDept(deptId1, dept.getParentId());
    }

    @Override
    public Long getSelfDeptId() {
        return getDeptIdByUserId(SecurityUtils.getUserId());
    }

    @Override
    public List<TreeSelect> treeSelect() {
        List<Dept> depts = list()
                .stream()
                .filter(dept -> Constants.DEL_FLAG_NORMAL.equals(dept.getDelFlag()))
                .toList();
        return buildDeptTreeSelect(depts);
    }

    @Override
    public List<TreeSelect> buildDeptTreeSelect(List<Dept> depts) {
        List<Dept> deptTrees = buildDeptTree(depts);
        return deptTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    @Override
    public List<Dept> buildDeptTree(List<Dept> depts) {
        List<Dept> returnList = new ArrayList<>();
        List<Long> tempList = depts.stream().map(Dept::getDeptId).toList();
        for (Dept dept : depts) {
            if (!tempList.contains(dept.getParentId())) {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }
        return returnList.isEmpty() ? depts : returnList;
    }

    @Override
    public Dept getDeptInfo(Long deptId) {
        Dept dept = deptMapper.selectById(deptId);
        if (dept == null) {
            throw new DataNotFoundException("部门不存在");
        }
        return dept;
    }

    @Override
    public List<Dept> selectDeptTreeList(Dept dept) {
        List<Dept> list = lambdaQuery()
                .eq(Dept::getDelFlag, Constants.DEL_FLAG_NORMAL)
                .eq(dept.getDeptName() != null, Dept::getDeptName, dept.getDeptName())
                .eq(dept.getStatus() != null, Dept::getStatus, dept.getStatus())
                .list();
        return buildDeptTree(list);
    }

    @Override
    public boolean addDept(Dept dept) {
        if (dept.getParentId() != null && !isParentDeptExist(dept.getParentId())) {
            throw new DataNotFoundException("父部门不存在或已经删除");
        }
        Dept existingDept = lambdaQuery()
                .eq(Dept::getDeptName, dept.getDeptName())
                .eq(Dept::getParentId, dept.getParentId())
                .one();
        if (existingDept != null) {
            if (Constants.DEL_FLAG_DELETED.equals(existingDept.getDelFlag())) {
                throw new DataOperationException("部门添加失败，请联系管理员恢复部门");
            }
            throw new DuplicateDataException("当前部门已存在");
        }
        dept.setCreateTime(LocalDateTime.now());
        return save(dept);
    }

    @Override
    public boolean updateDept(Dept dept) {
        if (dept.getParentId() != null && !isParentDeptExist(dept.getParentId())) {
            log.info("父部门 ID={} 不存在", dept.getParentId());
            throw new DataNotFoundException("父部门不存在，或已经删除");
        }
        Dept existingDept = lambdaQuery()
                .eq(Dept::getDeptName, dept.getDeptName())
                .eq(Dept::getParentId, dept.getParentId())
                .one();
        if (existingDept != null && !existingDept.getDeptId().equals(dept.getDeptId())) {
            throw new DuplicateDataException("当前部门已存在");
        }
        cascadeStatusBeforeUpdate(dept);
        boolean updated = updateById(dept);
        if (!updated) {
            throw new DataOperationException("部门修改失败");
        }
        return true;
    }

    private void cascadeStatusBeforeUpdate(Dept dept) {
        if (DeptStatus.DISABLED.getCode().equals(dept.getStatus())) {
            List<Dept> childDepts = lambdaQuery()
                    .eq(Dept::getParentId, dept.getDeptId())
                    .list();
            for (Dept childDept : childDepts) {
                childDept.setStatus(DeptStatus.DISABLED.getCode());
                updateDeptChildren(childDept);
            }
        } else if (DeptStatus.ACTIVE.getCode().equals(dept.getStatus())) {
            Long parentId = dept.getParentId();
            while (parentId != null && parentId != ROOT_DEPT_ID) {
                Dept parentDept = getById(parentId);
                if (parentDept == null || DeptStatus.DISABLED.getCode().equals(parentDept.getStatus())) {
                    throw new InvalidRequestException("存在当前部门的上级部门未启用，无法启用当前部门");
                }
                parentId = parentDept.getParentId();
            }
        }
    }

    @Override
    public boolean updateDeptChildren(Dept dept) {
        List<Dept> childDepts = lambdaQuery()
                .eq(Dept::getParentId, dept.getDeptId())
                .list();
        for (Dept childDept : childDepts) {
            childDept.setStatus(DeptStatus.DISABLED.getCode());
            if (!updateDeptChildren(childDept)) {
                return false;
            }
        }
        return updateById(dept);
    }

    @Override
    public boolean isParentDeptExist(Long deptId) {
        if (deptId == ROOT_DEPT_ID) {
            return true;
        }
        Dept dept = getById(deptId);
        return dept != null && Constants.DEL_FLAG_NORMAL.equals(dept.getDelFlag());
    }

    @Override
    public boolean deleteDept(Long deptId) {
        if (hasChildByDeptId(deptId)) {
            throw new ForbiddenOperationException("当前部门存在子部门，请先删除子部门");
        }
        if (hasUserByDeptId(deptId)) {
            throw new ForbiddenOperationException("当前部门存在关联用户，不允许删除");
        }
        Dept dept = new Dept();
        dept.setDeptId(deptId);
        dept.setDelFlag(Constants.DEL_FLAG_DELETED);
        boolean updated = updateById(dept);
        if (!updated) {
            throw new DataOperationException("部门删除失败");
        }
        return true;
    }

    @Override
    public boolean hasChildByDeptId(Long deptId) {
        Long count = lambdaQuery()
                .eq(Dept::getParentId, deptId)
                .eq(Dept::getDelFlag, Constants.DEL_FLAG_NORMAL)
                .count();
        return count > 0;
    }

    protected boolean hasUserByDeptId(Long deptId) {
        Long teacherCount = teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getDeptId, deptId));
        Long studentCount = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getUniversityId, deptId)
                .or()
                .eq(Student::getInstituteId, deptId)
                .or()
                .eq(Student::getMajorId, deptId)
                .or()
                .eq(Student::getClassId, deptId));
        Long staffCount = staffMapper.selectCount(new LambdaQueryWrapper<Staff>()
                .eq(Staff::getUniversityId, deptId)
                .or()
                .eq(Staff::getDeptId, deptId));
        return teacherCount > 0 || studentCount > 0 || staffCount > 0;
    }

    @Override
    public boolean updateDeptStatus(Long deptId, Integer status) {
        Dept dept = getById(deptId);
        if (dept == null) {
            throw new DataNotFoundException("部门不存在");
        }
        dept.setStatus(status);
        dept.setUpdateTime(LocalDateTime.now());
        boolean updated = updateById(dept);
        if (!updated) {
            throw new DataOperationException("部门状态修改失败");
        }
        return true;
    }

    @Override
    public boolean validateDept(Student student) {
        Long universityId = student.getUniversityId();
        Long instituteId = student.getInstituteId();
        Long majorId = student.getMajorId();
        Long classId = student.getClassId();
        if (universityId != null && instituteId != null) {
            if (!isParentDept(universityId, instituteId)) {
                return false;
            }
            if (majorId != null && !isParentDept(instituteId, majorId)) {
                return false;
            }
            if (classId != null && !isParentDept(majorId, classId)) {
                return false;
            }
        }
        return true;
    }

    private void recursionFn(List<Dept> list, Dept t) {
        List<Dept> childList = getChildList(list, t);
        t.setChildren(childList);
        for (Dept child : childList) {
            if (hasChild(list, child)) {
                recursionFn(list, child);
            }
        }
    }

    private List<Dept> getChildList(List<Dept> list, Dept t) {
        List<Dept> children = new ArrayList<>();
        Iterator<Dept> iterator = list.iterator();
        while (iterator.hasNext()) {
            Dept dept = iterator.next();
            if (dept.getParentId().longValue() == t.getDeptId().longValue()) {
                children.add(dept);
            }
        }
        return children;
    }

    private boolean hasChild(List<Dept> list, Dept t) {
        return !getChildList(list, t).isEmpty();
    }
}
