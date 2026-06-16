package com.lcx.campus.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.lcx.campus.constant.HttpStatus.FAIL;
import static com.lcx.campus.constant.HttpStatus.SUCCESS;

/**
 * <p>
 * 请求响应
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {
    private Integer code;
    // 返回的消息
    private String message;
    // 返回的数据
    private Object data;

    public static Result success() {
        return new Result(SUCCESS, "操作成功", null);
    }

    public static Result success(String message) {
        return new Result(SUCCESS, message, null);
    }

    public static Result success(String message, Object data) {
        return new Result(SUCCESS, message, data);
    }

    public static Result fail() {
        return new Result(FAIL, "fail", null);
    }

    public static Result fail(String message) {
        return new Result(FAIL, message, null);
    }

    public static Result fail(Integer code, String message) {
        return new Result(code, message, null);
    }
}
