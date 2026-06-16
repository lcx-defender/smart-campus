package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录日志分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LoginInfoQuery extends PageQuery {

    private String userName;
    private String ipaddr;
    private String loginLocation;
    private String browser;
    private String os;
    private String status;
}
