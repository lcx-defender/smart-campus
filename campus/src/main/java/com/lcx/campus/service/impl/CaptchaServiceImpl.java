package com.lcx.campus.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.FastByteArrayOutputStream;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static com.lcx.campus.constant.Constants.CAPTCHA_EXPIRATION;
import static com.lcx.campus.constant.RedisConstants.CAPTCHA_CODE_KEY;

/**
 * 验证码服务。
 *
 * @author 刘传星
 * @since 2025-03-06
 */
@Service
public class CaptchaServiceImpl {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 生成图形验证码并写入缓存。
     *
     * @param response HTTP 响应
     * @return 验证码 UUID 和 Base64 图片
     */
    public Map<String, String> getCode(HttpServletResponse response) {
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
        String uuid = IdUtil.simpleUUID();
        String code = lineCaptcha.getCode();
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        lineCaptcha.write(os);
        Map<String, String> result = new ConcurrentHashMap<>();
        result.put("uuid", uuid);
        result.put("img", Base64.encode(os.toByteArray()));
        String key = CAPTCHA_CODE_KEY + uuid;
        stringRedisTemplate.opsForValue().set(key, code, CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        return result;
    }
}
