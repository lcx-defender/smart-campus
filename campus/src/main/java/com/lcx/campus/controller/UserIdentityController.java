package com.lcx.campus.controller;

import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.IUserIdentityService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户身份切换控制器。
 */
@RestController
@RequestMapping("/user/identity")
public class UserIdentityController {

    @Resource
    private IUserIdentityService userIdentityService;

    /**
     * 查询当前用户可用身份。
     *
     * @return 当前用户身份列表
     */
    @GetMapping("/list")
    public Result listCurrentUserIdentities() {
        return Result.success("用户身份列表查询成功", userIdentityService.listCurrentUserIdentities());
    }

    /**
     * 切换当前登录身份。
     *
     * @param identityId 身份 ID
     * @return 切换后的登录用户信息
     */
    @PostMapping("/switch/{identityId}")
    public Result switchIdentity(@PathVariable Long identityId) {
        return Result.success("身份切换成功", userIdentityService.switchCurrentIdentity(identityId));
    }
}
