package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.TeacherUser;
import com.lcx.campus.domain.po.Teacher;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.TeacherQuery;
import com.lcx.campus.domain.query.TeacherUserQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.ITeacherService;
import jakarta.annotation.Resource;
import jakarta.websocket.server.PathParam;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/teacher")
public class TeacherController {

    @Resource
    private ITeacherService teacherService;

    /**
     * 分页查询教师基础信息。
     *
     * @param teacherQuery 查询条件
     * @return 分页结果
     */
    @Log(title = "查询教师列表", businessType = BusinessType.QUERY)
    @PreAuthorize("hasAnyAuthority('campus:teacher:list')")
    @PostMapping("/pageList")
    public Result listTeacher(@RequestBody TeacherQuery teacherQuery) {
        return Result.success("查询成功", teacherService.pageListTeacher(teacherQuery));
    }

    /**
     * 分页查询教师用户信息。
     *
     * @param teacherQuery 查询条件
     * @return 分页结果
     */
    @Log(title = "查询教师用户列表", businessType = BusinessType.QUERY)
    @PreAuthorize("hasAnyAuthority('campus:teacher:list')")
    @PostMapping("/pageTeacherUser")
    public Result pageTeacherUser(@RequestBody TeacherUserQuery teacherQuery) {
        return Result.success("查询成功", teacherService.pageListTeacherUser(teacherQuery));
    }

    /**
     * 新建教师类型用户。
     *
     * @param teacherUser 教师用户信息
     * @return 新建结果
     */
    @Log(title = "新建教师类型用户", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAnyAuthority('campus:teacher:add')")
    @PostMapping("/addTeacher")
    public Result addUserOfTeacher(@Validated({User.AddUserGroup.class, Teacher.addTeacher.class}) @RequestBody TeacherUser teacherUser) {
        User user = new User();
        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(teacherUser, user);
        BeanUtils.copyProperties(teacherUser, teacher);
        return Result.success("添加教师成功", teacherService.addTeacher(user, teacher));
    }

    /**
     * 修改教师用户信息。
     *
     * @param teacherUser 教师用户信息
     * @return 修改结果
     */
    @Log(title = "修改教师信息", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('campus:teacher:edit')")
    @PutMapping("/editTeacher")
    public Result editTeacher(@RequestBody TeacherUser teacherUser) {
        teacherService.editTeacherUser(teacherUser);
        return Result.success("修改成功", null);
    }

    /**
     * 学生视角检索教师信息。
     *
     * @param teacherName 教师名称
     * @return 教师信息列表
     */
    @Log(title = "学生检索查询教师信息", businessType = BusinessType.QUERY)
    @GetMapping("/getTeacherInfo")
    public Result getTeacherList(@PathParam("teacherName") String teacherName) {
        TeacherQuery query = new TeacherQuery();
        query.setTeacherName(teacherName);
        return Result.success("教师列表查询成功", teacherService.getTeacherList(query));
    }
}
