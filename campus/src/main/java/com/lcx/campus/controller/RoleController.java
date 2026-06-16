package com.lcx.campus.controller;

import com.lcx.campus.domain.po.Role;
import com.lcx.campus.domain.query.RoleQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.domain.vo.RoleMenusVo;
import com.lcx.campus.service.IRoleService;
import com.lcx.campus.utils.SecurityUtils;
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
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 角色管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/role")
public class RoleController {

    @Resource
    private IRoleService roleService;

    @GetMapping("/getCurrentRole")
    public Result getCurrentRole() {
        return Result.success("当前角色查询成功", roleService.getCurrentRole());
    }

    @PreAuthorize("hasAnyAuthority('system:role:list')")
    @GetMapping("/getAllRole")
    public Result getAllRole() {
        return Result.success("角色列表查询成功", roleService.list());
    }

    @PreAuthorize("hasAnyAuthority('system:role:list')")
    @PostMapping("/getPageList")
    public Result getPageList(@RequestBody RoleQuery query) {
        return Result.success("角色分页查询成功", roleService.getPageList(query));
    }

    @PreAuthorize("hasAnyAuthority('system:role:add')")
    @PostMapping("/addRole")
    public Result addRole(@Validated @RequestBody Role role) {
        role.setCreateBy(String.valueOf(SecurityUtils.getUserId()));
        role.setCreateTime(LocalDateTime.now());
        return Result.success("新增角色成功", roleService.save(role));
    }

    @PreAuthorize("hasAnyAuthority('system:role:remove')")
    @DeleteMapping("/deleteRole/{roleIds}")
    public Result deleteRole(@PathVariable Long[] roleIds) {
        roleService.deleteRoles(roleIds);
        return Result.success("删除角色成功");
    }

    @PreAuthorize("hasAnyAuthority('system:role:edit')")
    @PutMapping("/updateRole")
    public Result updateRole(@RequestBody Role role) {
        role.setUpdateBy(String.valueOf(SecurityUtils.getUserId()));
        role.setUpdateTime(LocalDateTime.now());
        return Result.success("修改角色成功", roleService.updateById(role));
    }

    @PreAuthorize("hasAnyAuthority('system:role:query')")
    @GetMapping("/getRole/{roleId}")
    public Result getRoleById(@PathVariable Long roleId) {
        return Result.success("角色详情查询成功", roleService.getById(roleId));
    }

    @GetMapping("/getMenusByRoleId/{roleId}")
    @PreAuthorize("hasAnyAuthority('system:role:query')")
    public Result getMenusByRoleId(@PathVariable Long roleId) {
        return Result.success("角色菜单查询成功", roleService.getMenusByRoleId(roleId));
    }

    @GetMapping("/getUsers/{roleId}")
    @PreAuthorize("hasAnyAuthority('system:role:query')")
    public Result getUsersByRoleId(@PathVariable Long roleId) {
        return Result.success("角色用户查询成功", roleService.getUsersByRoleId(roleId));
    }

    @PreAuthorize("hasAnyAuthority('system:role:grant')")
    @PutMapping("/grantRoleMenus")
    public Result grantRoleMenus(@Validated @RequestBody RoleMenusVo roleMenusVo) {
        roleService.grantRoleMenus(roleMenusVo);
        return Result.success("授权成功", null);
    }

    @PreAuthorize("hasAnyAuthority('system:role:unbind')")
    @DeleteMapping("/unbindRoleUsers/{roleId}")
    public Result unbindRoleUsers(@PathVariable Long roleId) {
        roleService.unbindRoleUsers(roleId);
        return Result.success("解绑成功");
    }
}
