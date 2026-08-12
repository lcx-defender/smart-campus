package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.po.Dept;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IDeptService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 部门与院校管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/dept")
public class DeptController {

    @Resource
    private IDeptService deptService;

    @GetMapping("/treeSelect")
    @Log(title = "获取部门选择菜单", businessType = BusinessType.QUERY)
    @PreAuthorize("hasAnyAuthority('system:dept:list')")
    public Result treeSelect() {
        return Result.success("部门树获取成功", deptService.treeSelect());
    }

    @PostMapping("/selectDeptTree")
    @PreAuthorize("hasAnyAuthority('system:dept:list')")
    @Log(title = "获取部门树形列表", businessType = BusinessType.QUERY)
    public Result selectDeptTreeList(@RequestBody Dept dept) {
        return Result.success("部门树查询成功", deptService.selectDeptTreeList(dept));
    }

    @PostMapping("/getDeptList")
    @PreAuthorize("hasAnyAuthority('system:dept:list')")
    @Log(title = "获取部门列表", businessType = BusinessType.QUERY)
    public Result getDeptList(@RequestBody Dept dept) {
        return Result.success("部门列表查询成功",
                deptService.lambdaQuery()
                        .eq(dept.getDeptName() != null, Dept::getDeptName, dept.getDeptName())
                        .eq(dept.getParentId() != null, Dept::getParentId, dept.getParentId())
                        .eq(dept.getLevel() != null, Dept::getLevel, dept.getLevel())
                        .eq(dept.getStatus() != null, Dept::getStatus, dept.getStatus())
                        .list()
        );
    }

    @PostMapping("/addDept")
    @PreAuthorize("hasAnyAuthority('system:dept:add')")
    @Log(title = "部门新增", businessType = BusinessType.INSERT)
    public Result addDept(@Validated({Dept.insert.class}) @RequestBody Dept dept) {
        deptService.addDept(dept);
        return Result.success("部门添加成功", null);
    }

    @DeleteMapping("/deleteDept/{deptId}")
    @PreAuthorize("hasAnyAuthority('system:dept:remove')")
    @Log(title = "部门删除", businessType = BusinessType.DELETE)
    public Result deleteDept(@PathVariable Long deptId) {
        deptService.deleteDept(deptId);
        return Result.success("部门删除成功", null);
    }

    @PutMapping("/updateDept")
    @PreAuthorize("hasAnyAuthority('system:dept:edit')")
    @Log(title = "部门更新", businessType = BusinessType.UPDATE)
    public Result updateDept(@Validated({Dept.update.class}) @RequestBody Dept dept) {
        deptService.updateDept(dept);
        return Result.success("部门修改成功", null);
    }

    @PutMapping("/updateDeptStatus")
    @PreAuthorize("hasAnyAuthority('system:dept:edit')")
    @Log(title = "部门状态更新", businessType = BusinessType.UPDATE)
    public Result updateDeptStatus(@RequestParam Long deptId, @RequestParam Integer status) {
        deptService.updateDeptStatus(deptId, status);
        return Result.success("部门状态修改成功");
    }

    @GetMapping("/getDeptInfo/{deptId}")
    @PreAuthorize("hasAnyAuthority('system:dept:query')")
    @Log(title = "部门详情查询", businessType = BusinessType.QUERY)
    public Result getDeptInfo(@PathVariable Long deptId) {
        return Result.success("部门详情查询成功", deptService.getDeptInfo(deptId));
    }
}
