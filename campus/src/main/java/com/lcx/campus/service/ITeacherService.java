package com.lcx.campus.service;

import com.lcx.campus.domain.po.Teacher;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.TeacherQuery;
import com.lcx.campus.domain.query.TeacherUserQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.domain.dto.TeacherUser;

import java.util.List;

/**
 * <p>
 * 教师表 服务类
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface ITeacherService extends IService<Teacher> {

    Long addTeacher(User user, Teacher teacher);

    PageVo<Teacher> pageListTeacher(TeacherQuery query);

    /**
     * 分页查询教师用户列表
     */
    PageVo<TeacherUser> pageListTeacherUser(TeacherUserQuery query);
    /**
     * 修改教师用户信息
     */
    boolean editTeacherUser(TeacherUser teacherUser);

    List<Teacher> getTeacherList(TeacherQuery query);
}
