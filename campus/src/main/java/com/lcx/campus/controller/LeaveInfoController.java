package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.po.LeaveInfo;
import com.lcx.campus.domain.po.Student;
import com.lcx.campus.domain.query.LeaveInfoQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.ApprovalStatus;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.enums.UserType;
import com.lcx.campus.mapper.StudentMapper;
import com.lcx.campus.service.LeaveInfoService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 请假信息控制器。
 */
@RestController
@RequestMapping("/leaveInfo")
public class LeaveInfoController {

    @Resource
    private LeaveInfoService leaveInfoService;

    @Resource
    private StudentMapper studentMapper;

    /**
     * 分页查询请假信息，教师和管理员可查看权限范围内数据，学生仅查看本人数据。
     *
     * @param leaveInfo 查询条件
     * @return 分页结果
     */
    @PostMapping("/getLeaveInfoPage")
    @PreAuthorize("hasAnyAuthority('campus:leaveInfo:list')")
    @Log(title = "分页查询请假信息", businessType = BusinessType.QUERY)
    public Result getLeaveInfoPage(@RequestBody LeaveInfoQuery query) {
        return Result.success("请假信息分页查询成功", leaveInfoService.getLeaveInfoPage(query));
    }

    /**
     * 查询当前学生个人请假列表。
     *
     * @return 请假信息列表
     */
    @GetMapping("/getLeaveInfoList")
    @Log(title = "学生查询个人请假信息列表", businessType = BusinessType.QUERY)
    public Result getSelfLeaveInfoList() {
        return Result.success("个人请假列表查询成功", leaveInfoService.getLeaveInfoList(new LeaveInfoQuery()));
    }

    /**
     * 学生提交请假信息。
     *
     * @param leaveInfo 请假信息
     * @return 提交结果
     */
    @PostMapping("/addLeaveInfo")
    @Log(title = "提交请假信息", businessType = BusinessType.INSERT)
    public Result addLeaveInfo(@Validated @RequestBody LeaveInfo leaveInfo) {
        if (leaveInfoService.addLeaveInfo(leaveInfo)) {
            return Result.success("请假信息提交成功");
        }
        return Result.fail("请假信息提交失败");
    }

    /**
     * 修改本人请假信息。
     *
     * @param leaveInfo 请假信息
     * @return 修改结果
     */
    @PutMapping("/updateLeaveInfo")
    @Log(title = "修改请假信息", businessType = BusinessType.UPDATE)
    public Result updateLeaveInfo(@Validated(value = LeaveInfo.update.class) @RequestBody LeaveInfo leaveInfo) {
        if (leaveInfoService.updateLeaveInfo(leaveInfo)) {
            return Result.success("请假信息修改成功");
        }
        return Result.fail("请假信息修改失败");
    }

    /**
     * 学生撤销请假申请。
     *
     * @param leaveInfoId 请假信息 ID
     * @return 撤销结果
     */
    @PutMapping("/cancelLeaveInfo/{leaveInfoId}")
    @Log(title = "学生撤销请假申请", businessType = BusinessType.UPDATE)
    public Result cancelSelfLeaveInfo(@PathVariable Long leaveInfoId) {
        LeaveInfo existLeaveInfo = leaveInfoService.getById(leaveInfoId);
        if (StringUtils.isNull(existLeaveInfo)) {
            return Result.fail("请假信息不存在");
        }

        Long userId = SecurityUtils.getUserId();
        String currentUserType = SecurityUtils.getCurrentUserType();
        if (UserType.STUDENT.getCode().equals(currentUserType)) {
            Student student = studentMapper.selectById(userId);
            if (!student.getStudentId().equals(existLeaveInfo.getApplicant())) {
                return Result.fail("非学生用户本人，无法撤销");
            }
        } else {
            return Result.fail("非学生用户，无法撤销");
        }
        existLeaveInfo.setApprovalStatus(ApprovalStatus.CANCEL.getCode());
        return leaveInfoService.updateById(existLeaveInfo) ? Result.success("撤销成功") : Result.fail("更新失败");
    }

    /**
     * 教师审批通过请假信息。
     *
     * @param leaveInfoId 请假信息 ID
     * @return 审批结果
     */
    @PutMapping("/approveLeaveInfo/{leaveInfoId}")
    @Log(title = "审批请假信息", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('campus:leaveInfo:check')")
    public Result approveLeaveInfo(@PathVariable Long leaveInfoId) {
        LeaveInfo leaveInfo = new LeaveInfo();
        leaveInfo.setLeaveInfoId(leaveInfoId);
        leaveInfo.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
        if (leaveInfoService.check(leaveInfo)) {
            return Result.success("审批通过成功");
        }
        return Result.fail("请假信息审批失败");
    }

    /**
     * 教师驳回请假信息。
     *
     * @param leaveInfoId 请假信息 ID
     * @return 驳回结果
     */
    @PutMapping("/rejectLeaveInfo/{leaveInfoId}")
    @Log(title = "驳回请假信息", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('campus:leaveInfo:check')")
    public Result rejectLeaveInfo(@PathVariable Long leaveInfoId) {
        LeaveInfo leaveInfo = new LeaveInfo();
        leaveInfo.setLeaveInfoId(leaveInfoId);
        leaveInfo.setApprovalStatus(ApprovalStatus.REJECTED.getCode());
        if (leaveInfoService.check(leaveInfo)) {
            return Result.success("驳回成功");
        }
        return Result.fail("请假信息驳回失败");
    }

    /**
     * 查询请假信息详情。
     *
     * @param leaveInfoId 请假信息 ID
     * @return 请假信息详情
     */
    @GetMapping("/getLeaveInfo/{leaveInfoId}")
    @Log(title = "查询请假信息", businessType = BusinessType.QUERY)
    public Result getLeaveInfo(@PathVariable Long leaveInfoId) {
        LeaveInfo leaveInfo = leaveInfoService.getById(leaveInfoId);
        if (leaveInfo == null) {
            return Result.fail("请假信息不存在");
        }
        return Result.success("请假信息详情查询成功", leaveInfo);
    }
}
