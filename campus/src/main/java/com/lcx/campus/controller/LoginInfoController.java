package com.lcx.campus.controller;

import com.lcx.campus.domain.query.LoginInfoQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.ILoginInfoService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统登录日志控制器。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@RestController
@RequestMapping("/login-info")
public class LoginInfoController {

    @Resource
    private ILoginInfoService loginInfoService;

    /**
     * 分页查询登录日志。
     *
     * @param loginInfo 查询条件
     * @return 分页结果
     */
    @PostMapping("/pageList")
    @PreAuthorize("hasAnyAuthority('monitor:logininfo:list')")
    public Result getLoginInfoList(@RequestBody LoginInfoQuery query) {
        return Result.success("查询成功", loginInfoService.getLoginInfoList(query));
    }

    /**
     * 删除登录日志。
     *
     * @param infoIds 登录日志 ID 数组
     * @return 删除结果
     */
    @DeleteMapping("/delete/{infoIds}")
    @PreAuthorize("hasAnyAuthority('monitor:logininfo:remove')")
    public Result deleteLoginInfo(@PathVariable Long[] infoIds) {
        loginInfoService.deleteLoginInfo(infoIds);
        return Result.success("删除成功", null);
    }

    /**
     * 清空登录日志。
     *
     * @return 清空结果
     */
    @DeleteMapping("/clear")
    @PreAuthorize("hasAnyAuthority('monitor:logininfo:remove')")
    public Result clearLoginInfo() {
        loginInfoService.clearLoginInfo();
        return Result.success("清空登录记录成功", null);
    }
}
