package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统登录日志实体，记录用户登录成功或失败信息。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_login_info")
public class LoginInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 访问 ID。
     */
    @TableId(value = "info_id", type = IdType.AUTO)
    private Long infoId;

    /**
     * 用户 ID。
     */
    private Long userId;

    /**
     * 登录 IP 地址。
     */
    private String loginIp;

    /**
     * 登录地点。
     */
    private String loginLocation;

    /**
     * 浏览器类型。
     */
    private String browser;

    /**
     * 操作系统。
     */
    private String os;

    /**
     * 登录状态，0 表示成功，1 表示失败。
     */
    private String loginStatus;

    /**
     * 提示消息。
     */
    private String msg;

    /**
     * 登录时间。
     */
    private LocalDateTime loginTime;
}
