package com.lcx.campus.controller;

import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.service.impl.CaptchaServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 验证码操作控制器。
 *
 * @author 刘传星
 * @since 2025-03-06
 */
@RestController
public class CaptchaController {

    @Resource
    private CaptchaServiceImpl captchaService;

    /**
     * 获取图形验证码。
     *
     * @param response HTTP 响应
     * @return 验证码信息
     */
    @GetMapping("/captchaImage")
    public Result getCode(HttpServletResponse response) {
        return Result.success("验证码获取成功", captchaService.getCode(response));
    }
}
