package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.dto.TeacherUser;
import com.lcx.campus.domain.po.Dept;
import com.lcx.campus.domain.po.Teacher;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.po.UserIdentity;
import com.lcx.campus.domain.query.TeacherQuery;
import com.lcx.campus.domain.query.TeacherUserQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.enums.DeptLevel;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.exception.common.ForbiddenOperationException;
import com.lcx.campus.mapper.TeacherMapper;
import com.lcx.campus.service.IDeptService;
import com.lcx.campus.service.IRoleService;
import com.lcx.campus.service.ITeacherService;
import com.lcx.campus.service.IUserIdentityService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 教师服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements ITeacherService {

    @Resource
    private IUserService userService;

    @Resource
    private TeacherMapper teacherMapper;

    @Resource
    private IRoleService roleService;

    @Resource
    private IDeptService deptService;

    @Resource
    private IUserIdentityService userIdentityService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addTeacher(User user, Teacher teacher) {
        Long userId = userService.creatUserIfNotExist(user);
        if (userId == null) {
            throw new DataOperationException("添加用户失败");
        }
        teacher.setUserId(userId);
        Long tenantId = resolveUniversityId(teacher.getDeptId());
        teacher.setTenantId(tenantId);
        UserIdentity identity = userIdentityService.createIdentity(
                userId,
                tenantId,
                UserType.TEACHER.getCode(),
                userId,
                teacher.getTeacherName()
        );
        teacher.setIdentityId(identity.getIdentityId());
        int insert = teacherMapper.insert(teacher);
        if (insert <= 0) {
            throw new DataOperationException("添加教师信息失败");
        }
        return userId;
    }

    private Long resolveUniversityId(Long deptId) {
        Dept dept = deptService.getById(deptId);
        while (dept != null && dept.getLevel() != DeptLevel.UNIVERSITY.getLevel()) {
            dept = deptService.getById(dept.getParentId());
        }
        return dept == null ? null : dept.getDeptId();
    }

    @Override
    public PageVo<Teacher> pageListTeacher(TeacherQuery teacher) {
        Page<Teacher> queryPage = teacher.toMpPage();
        boolean isAdmin = roleService.isAdmin(SecurityUtils.getUserId());
        if (!isAdmin && teacher.getDeptId() != null && !deptService.isParentDept(deptService.getSelfDeptId(), teacher.getDeptId())) {
            throw new ForbiddenOperationException("没有权限查询该部门的教师信息");
        }
        Page<Teacher> resPage = lambdaQuery()
                .like(StringUtils.hasText(teacher.getTeacherName()), Teacher::getTeacherName, teacher.getTeacherName())
                .eq(teacher.getDeptId() != null, Teacher::getDeptId, teacher.getDeptId())
                .eq(teacher.getPositionStatus() != null, Teacher::getPositionStatus, teacher.getPositionStatus())
                .eq(StringUtils.hasText(teacher.getTitle()), Teacher::getTitle, teacher.getTitle())
                .page(queryPage);
        return PageVo.of(resPage);
    }

    @Override
    public PageVo<TeacherUser> pageListTeacherUser(TeacherUserQuery teacherUser) {
        Page<TeacherUser> queryPage = teacherUser.toMpPage();
        List<TeacherUser> teacherUsers = teacherMapper.pageListTeacherUser(queryPage, teacherUser);
        return PageVo.of(queryPage.setRecords(teacherUsers));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editTeacherUser(TeacherUser teacherUser) {
        Teacher teacher = new Teacher();
        User user = new User();
        BeanUtils.copyProperties(teacherUser, teacher);
        BeanUtils.copyProperties(teacherUser, user);
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
        teacher.setUpdateTime(LocalDateTime.now());
        teacherMapper.updateById(teacher);
        return true;
    }

    @Override
    public List<Teacher> getTeacherList(TeacherQuery teacher) {
        return lambdaQuery()
                .like(StringUtils.hasText(teacher.getTeacherName()), Teacher::getTeacherName, teacher.getTeacherName())
                .eq(teacher.getDeptId() != null, Teacher::getDeptId, teacher.getDeptId())
                .eq(teacher.getPositionStatus() != null, Teacher::getPositionStatus, teacher.getPositionStatus())
                .eq(StringUtils.hasText(teacher.getTitle()), Teacher::getTitle, teacher.getTitle())
                .list();
    }
}
