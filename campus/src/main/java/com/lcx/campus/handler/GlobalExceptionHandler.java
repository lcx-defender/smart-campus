package com.lcx.campus.handler;

import com.lcx.campus.constant.Constants;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.exception.BaseException;
import com.lcx.campus.utils.AsyncFactory;
import com.lcx.campus.utils.AsyncManager;
import com.lcx.campus.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.lcx.campus.constant.HttpStatus.FORBIDDEN;
import static com.lcx.campus.constant.HttpStatus.UNAUTHORIZED;

/**
 * 全局异常处理器。
 *
 * @author 刘传星
 * @since 2025-03-06
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务主动抛出的基础异常。
     *
     * @param e 业务异常
     * @return 统一响应体
     */
    @ExceptionHandler(BaseException.class)
    public Result handleBaseException(BaseException e) {
        String message = StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "操作失败";
        log.warn("Business exception: {}", message);
        return e.getCode() == null ? Result.fail(message) : Result.fail(e.getCode(), message);
    }

    /**
     * Handle authentication failures.
     *
     * @param e authentication exception
     * @return common response body
     */
    @ExceptionHandler(AuthenticationException.class)
    public Result handleAuthenticationException(AuthenticationException e) {
        log.warn("认证失败", e);
        return Result.fail(UNAUTHORIZED, "认证失败: " + (StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "未知错误"));
    }

    /**
     * Handle access denied failures.
     *
     * @param e access denied exception
     * @return common response body
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限不足", e);
        return Result.fail(FORBIDDEN ,"权限不足: " + (StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "未知错误"));
    }

    /**
     * Handle unclassified system exceptions.
     *
     * @param e system exception
     * @return common response body
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统异常", e);
        if (SecurityUtils.getLoginUser() != null) {
            AsyncManager.me().execute(AsyncFactory.recordLoginInfo(SecurityUtils.getLoginUser().getUserId(), Constants.LOGIN_FAIL, "用户不存在或密码错误"));
        }
        return Result.fail(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "操作失败");
    }
}
