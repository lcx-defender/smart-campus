package com.lcx.campus.controller;

import com.lcx.campus.domain.dto.LoginBody;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IMenuService;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录模块控制器。
 *
 * @author 刘传星
 * @since 2025-04-07
 */
@RestController
public class LoginController {

    @Resource
    private IUserService userService;

    @Resource
    private IMenuService menuService;

    @PostMapping("/loginByUsername")
    public Result loginByUsername(@RequestBody LoginBody loginBody) {
        return Result.success("登录成功", userService.loginByUsername(loginBody));
    }

    @PostMapping("/loginByStudentId")
    public Result loginByStudentId(@RequestBody LoginBody loginBody) {
        return Result.success("登录成功", userService.loginByStudentId(loginBody));
    }

    @GetMapping("/getRouters")
    public Result getRouters() {
        Long userId = SecurityUtils.getUserId();
        return Result.success("路由获取成功", menuService.getRouters(userId));
    }
}
