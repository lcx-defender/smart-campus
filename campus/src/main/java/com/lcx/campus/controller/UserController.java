package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.dto.PasswordBody;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.query.UserQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.domain.vo.UserRolesVo;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.enums.UserStatus;
import com.lcx.campus.service.IRoleService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.SecurityUtils;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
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

import java.util.ArrayList;
import java.util.List;

/**
 * 用户信息管理控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    @Resource
    private IRoleService roleService;

    @PostMapping("/pageList")
    @PreAuthorize("hasAnyAuthority('system:user:list')")
    public Result pageUserList(@RequestBody UserQuery query) {
        return Result.success("查询用户列表成功", userService.pageUserList(query));
    }

    @Log(title = "新建系统用户", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAnyAuthority('system:user:add')")
    @PostMapping("/addUser")
    public Result addUserOfAdmin(@Validated(User.AddUserGroup.class) @RequestBody User user) {
        return Result.success("添加用户成功", userService.addUserOfAdmin(user));
    }

    @Log(title = "删除用户", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAnyAuthority('system:user:remove')")
    @DeleteMapping("/deleteUsers/{userIds}")
    public Result deleteUser(@PathVariable Long[] userIds) {
        List<User> users = new ArrayList<>();
        for (Long userId : userIds) {
            if (userId != null && !roleService.isAdmin(userId)) {
                User user = new User();
                user.setUserId(userId);
                user.setUserStatus(UserStatus.DELETED.getCode());
                users.add(user);
            }
        }
        if (StringUtils.isEmpty(users)) {
            return Result.fail("没有可删除的用户");
        }
        return userService.updateBatchById(users) ? Result.success("用户删除成功") : Result.fail("用户删除失败");
    }

    @Log(title = "修改用户信息", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('system:user:edit')")
    @PutMapping("/updateUser")
    public Result updateUser(@Validated(User.UpdateUserGroup.class) @RequestBody User user) {
        if (roleService.isAdmin(user.getUserId())) {
            return Result.fail("管理员账户仅可自行修改");
        }
        userService.updateUser(user);
        return Result.success("更新用户信息成功", null);
    }

    @Log(title = "修改个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updateSelfInfo")
    public Result updateSelfInfo(@RequestBody User user) {
        userService.updateSelfInfo(user);
        return Result.success("更新用户信息成功", null);
    }

    @GetMapping("/getUser/{userId}")
    @PreAuthorize("hasAnyAuthority('system:user:query')")
    public Result getUser(@PathVariable Long userId) {
        User user = userService.getById(userId);
        if (StringUtils.isNull(user)) {
            return Result.fail("用户不存在");
        }
        user.setPassword(null);
        return Result.success("用户详情查询成功", user);
    }

    @PreAuthorize("hasAnyAuthority('system:user:query')")
    @GetMapping("/getUserRole/{userId}")
    public Result getUserRole(@PathVariable Long userId) {
        return Result.success("用户角色查询成功", roleService.getUserRole(userId));
    }

    @GetMapping("/getSelfInfo")
    public Result getSelfInfo() {
        return Result.success("个人信息查询成功", userService.getSelfInfo());
    }

    @Log(title = "管理员修改他人密码", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('system:user:reset')")
    @PutMapping("/resetPassword")
    public Result resetPassword(
            @Validated(PasswordBody.AdminResetGroup.class) @RequestBody PasswordBody passwordBody) {
        if (roleService.isAdmin(passwordBody.getUserId())) {
            return Result.fail("无法修改管理员账户");
        }
        userService.resetPassword(passwordBody);
        return Result.success("重置密码成功");
    }

    @Log(title = "修改个人密码", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePassword")
    public Result updatePassword(
            @Validated(PasswordBody.UserUpdateGroup.class) @RequestBody PasswordBody passwordBody, HttpServletRequest request) {
        userService.updatePassword(passwordBody, request);
        return Result.success("修改成功，请重新登录", null);
    }

    @Log(title = "封禁用户", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('system:user:ban')")
    @PutMapping("/banUser/{userIds}")
    public Result banUser(@PathVariable Long[] userIds) {
        List<User> users = new ArrayList<>();
        for (Long userId : userIds) {
            if (userId != null && !roleService.isAdmin(userId)) {
                User user = new User();
                user.setUserId(userId);
                user.setUserStatus(UserStatus.DISABLE.getCode());
                users.add(user);
            }
        }
        if (StringUtils.isEmpty(users)) {
            return Result.fail("没有可封禁的用户");
        }
        return userService.updateBatchById(users) ? Result.success("用户封禁成功") : Result.fail("用户封禁失败");
    }

    @Log(title = "恢复用户", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('system:user:recover')")
    @PutMapping("/recoverUser/{userIds}")
    public Result recoverUser(@PathVariable Long[] userIds) {
        List<User> users = new ArrayList<>();
        for (Long userId : userIds) {
            if (userId != null) {
                User user = new User();
                user.setUserId(userId);
                user.setUserStatus(UserStatus.OK.getCode());
                users.add(user);
            }
        }
        if (StringUtils.isEmpty(users)) {
            return Result.fail("没有可恢复的用户");
        }
        return userService.updateBatchById(users) ? Result.success("用户恢复成功") : Result.fail("用户恢复失败");
    }

    @Log(title = "修改用户角色", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAnyAuthority('system:user:grant')")
    @PutMapping("/updateUserRoles")
    public Result updateUserRoles(@RequestBody UserRolesVo userRolesVo) {
        if (roleService.isAdmin(userRolesVo.getUserId()) && !roleService.isAdmin(SecurityUtils.getUserId())) {
            return Result.fail("管理员账户仅可自行修改");
        }
        userService.updateUserRoles(userRolesVo);
        return Result.success("修改用户角色成功");
    }
}
