package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.StaffUserDto;
import com.lcx.campus.domain.query.StaffQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IStaffService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 职工管理控制器。
 */
@RestController
@RequestMapping("/staff")
public class StaffController {

    @Resource
    private IStaffService staffService;

    /**
     * 分页查询职工信息。
     *
     * @param staff 查询条件
     * @return 分页结果
     */
    @PreAuthorize("hasAnyAuthority('campus:staff:list')")
    @PostMapping("/pageList")
    public Result pageList(@RequestBody StaffQuery query) {
        return Result.success("职工分页查询成功", staffService.pageStaff(query));
    }

    /**
     * 新增职工用户。
     *
     * @param staffUserDto 职工用户信息
     * @return 新增结果
     */
    @PreAuthorize("hasAnyAuthority('campus:staff:add')")
    @Log(title = "新增职工", businessType = BusinessType.INSERT)
    @PostMapping("/addStaff")
    public Result addStaff(@Validated @RequestBody StaffUserDto staffUserDto) {
        return Result.success("新增职工成功", staffService.addStaff(staffUserDto));
    }

    /**
     * 修改职工用户。
     *
     * @param staffUserDto 职工用户信息
     * @return 修改结果
     */
    @PreAuthorize("hasAnyAuthority('campus:staff:edit')")
    @Log(title = "修改职工", businessType = BusinessType.UPDATE)
    @PutMapping("/editStaff")
    public Result editStaff(@RequestBody StaffUserDto staffUserDto) {
        staffService.editStaff(staffUserDto);
        return Result.success("修改职工成功");
    }
}
