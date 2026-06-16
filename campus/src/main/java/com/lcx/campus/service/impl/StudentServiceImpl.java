package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.dto.StudentUser;
import com.lcx.campus.domain.po.Dept;
import com.lcx.campus.domain.po.Student;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.domain.query.StudentUserQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.enums.DeptLevel;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.exception.common.ForbiddenOperationException;
import com.lcx.campus.exception.common.InvalidRequestException;
import com.lcx.campus.mapper.StudentMapper;
import com.lcx.campus.mapper.TeacherMapper;
import com.lcx.campus.mapper.UserMapper;
import com.lcx.campus.service.IDeptService;
import com.lcx.campus.service.IStudentService;
import com.lcx.campus.service.IUserIdentityService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 学生服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements IStudentService {

    @Resource
    private IUserService userService;

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private TeacherMapper teacherMapper;

    @Resource
    private IDeptService deptService;

    @Resource
    private IUserIdentityService userIdentityService;

    @Override
    public PageVo<StudentUser> pageStudentUser(StudentUserQuery studentUser) {
        Page<StudentUser> queryPage = studentUser.toMpPage();
        Dept queryDept = null;
        if (StringUtils.isNotNull(studentUser.getDeptId())) {
            queryDept = deptService.getById(studentUser.getDeptId());
            if (queryDept == null) {
                throw new DataNotFoundException("查询的部门不存在");
            }
        }
        applyStudentUserScope(studentUser, queryDept);
        Page<StudentUser> resPage = studentMapper.selectStudentUserPage(queryPage, studentUser);
        return PageVo.of(resPage);
    }

    private void applyStudentUserScope(StudentUserQuery studentUser, Dept queryDept) {
        Long currentUserId = SecurityUtils.getUserId();
        String currentUserType = SecurityUtils.getCurrentUserType();
        if (UserType.SYSTEM.getCode().equals(currentUserType)) {
            if (StringUtils.isNull(queryDept)) {
                studentUser.setUniversityId(null);
                studentUser.setInstituteId(null);
                studentUser.setMajorId(null);
                studentUser.setClassId(null);
            } else {
                setQueryOrThrow(queryDept, studentUser, queryDept);
            }
            return;
        }
        if (UserType.TEACHER.getCode().equals(currentUserType)) {
            Dept dept = teacherMapper.selectDeptByUserId(currentUserId);
            if (StringUtils.isNotNull(queryDept)) {
                setQueryOrThrow(queryDept, studentUser, dept);
                return;
            }
            applyTeacherDefaultScope(studentUser, dept);
        }
    }

    private void applyTeacherDefaultScope(StudentUserQuery studentUser, Dept dept) {
        if (dept.getLevel().equals(DeptLevel.UNIVERSITY.getLevel())) {
            studentUser.setUniversityId(dept.getDeptId());
            studentUser.setInstituteId(null);
            studentUser.setMajorId(null);
            studentUser.setClassId(null);
        } else if (dept.getLevel().equals(DeptLevel.INSTITUTE.getLevel())) {
            studentUser.setInstituteId(dept.getDeptId());
        } else if (dept.getLevel().equals(DeptLevel.MAJOR.getLevel())) {
            studentUser.setMajorId(dept.getDeptId());
        } else if (dept.getLevel().equals(DeptLevel.CLAZZ.getLevel())) {
            studentUser.setClassId(dept.getDeptId());
        }
    }

    private void setQueryOrThrow(Dept queryDept, StudentUserQuery studentUser, Dept dept) {
        StudentUserQuery scoped = setQuery(queryDept, studentUser, dept);
        if (StringUtils.isNull(scoped)) {
            throw new ForbiddenOperationException("查询的部门不在教师权限范围内");
        }
    }

    private StudentUserQuery setQuery(Dept queryDept, StudentUserQuery studentUser, Dept dept) {
        if ((queryDept.getLevel() >= dept.getLevel()) && deptService.isParentDept(dept.getDeptId(), queryDept.getDeptId())) {
            if (queryDept.getLevel().equals(DeptLevel.UNIVERSITY.getLevel())) {
                studentUser.setUniversityId(queryDept.getDeptId());
                studentUser.setInstituteId(null);
                studentUser.setMajorId(null);
                studentUser.setClassId(null);
            } else if (queryDept.getLevel().equals(DeptLevel.INSTITUTE.getLevel())) {
                studentUser.setUniversityId(null);
                studentUser.setInstituteId(queryDept.getDeptId());
                studentUser.setMajorId(null);
                studentUser.setClassId(null);
            } else if (queryDept.getLevel().equals(DeptLevel.MAJOR.getLevel())) {
                studentUser.setUniversityId(null);
                studentUser.setInstituteId(null);
                studentUser.setMajorId(queryDept.getDeptId());
                studentUser.setClassId(null);
            } else if (queryDept.getLevel().equals(DeptLevel.CLAZZ.getLevel())) {
                studentUser.setUniversityId(null);
                studentUser.setInstituteId(null);
                studentUser.setMajorId(null);
                studentUser.setClassId(queryDept.getDeptId());
            }
            return studentUser;
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addStudent(User user, Student student) {
        Long userId = userService.creatUserIfNotExist(user);
        if (userId == null) {
            throw new DataOperationException("学生用户添加失败，请检查用户信息是否完整或已存在");
        }
        student.setUserId(userId);
        if (!deptService.validateDept(student)) {
            throw new InvalidRequestException("学生的单位信息不合规");
        }
        student.setTenantId(student.getUniversityId());
        UserIdentity identity = userIdentityService.createIdentity(
                userId,
                student.getUniversityId(),
                UserType.STUDENT.getCode(),
                userId,
                student.getStudentName()
        );
        student.setIdentityId(identity.getIdentityId());
        int insert = studentMapper.insert(student);
        if (insert <= 0) {
            throw new DataOperationException("添加学生信息失败");
        }
        return userId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAddStudent(List<StudentUser> studentUsers) {
        List<Student> students = new ArrayList<>();
        for (StudentUser studentUser : studentUsers) {
            User user = new User();
            BeanUtils.copyProperties(studentUser, user);
            Long userId = userService.creatUserIfNotExist(user);
            if (userId == null) {
                throw new DataOperationException("学生用户添加失败，请检查用户信息是否完整或已存在");
            }
            Student student = new Student();
            BeanUtils.copyProperties(studentUser, student);
            student.setUserId(userId);
            if (!deptService.validateDept(student)) {
                throw new InvalidRequestException("学生的单位信息不合规");
            }
            student.setTenantId(student.getUniversityId());
            UserIdentity identity = userIdentityService.createIdentity(
                    userId,
                    student.getUniversityId(),
                    UserType.STUDENT.getCode(),
                    userId,
                    student.getStudentName()
            );
            student.setIdentityId(identity.getIdentityId());
            students.add(student);
        }
        boolean saved = saveBatch(students);
        if (!saved) {
            throw new DataOperationException("添加学生失败");
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editStudent(StudentUser studentUser) {
        User user = new User();
        Student student = new Student();
        BeanUtils.copyProperties(studentUser, user);
        BeanUtils.copyProperties(studentUser, student);
        userService.updateUser(user);
        boolean updated = updateById(student);
        if (!updated) {
            throw new DataOperationException("修改失败");
        }
        return true;
    }

    @Override
    public List<StudentUser> selectStudentUserList(StudentUserQuery studentUser) {
        return studentMapper.selectStudentUserList(studentUser);
    }
}
