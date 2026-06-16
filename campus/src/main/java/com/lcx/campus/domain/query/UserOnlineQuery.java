package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 在线用户分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserOnlineQuery extends PageQuery {

    private Long userId;
    private String loginLocation;
}
