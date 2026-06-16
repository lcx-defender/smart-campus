package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.domain.query.UserOnlineQuery;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IUserOnlineService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户在线监控控制器。
 *
 * @author 刘传星
 * @since 2025-05-14
 */
@RestController
@RequestMapping("/user-online")
public class UserOnlineController {

    @Resource
    private IUserOnlineService userOnlineService;

    /**
     * 获取在线用户分页列表。
     *
     * @param userOnline 查询条件
     * @return 分页结果
     */
    @PreAuthorize("hasAnyAuthority('monitor:online:list')")
    @PostMapping("/getPageList")
    @Log(title = "获取在线用户分页列表", businessType = BusinessType.QUERY)
    public Result getUserOnlinePage(@RequestBody UserOnlineQuery query) {
        return Result.success("在线用户分页查询成功", userOnlineService.getUserOnlinePage(query));
    }

    /**
     * 强制用户退出登录。
     *
     * @param tokenId 登录令牌 ID
     * @return 强退结果
     */
    @PreAuthorize("hasAnyAuthority('monitor:online:forceLogout')")
    @Log(title = "强制退出用户", businessType = BusinessType.DELETE)
    @DeleteMapping("/forceLogout/{tokenId}")
    public Result forceLogout(@PathVariable String tokenId) {
        userOnlineService.forceLogout(tokenId);
        return Result.success("强制退出成功", null);
    }
}
