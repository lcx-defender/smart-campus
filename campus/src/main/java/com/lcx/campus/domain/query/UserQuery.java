package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserQuery extends PageQuery {

    private String nickname;
    private String email;
    private String phone;
    private Integer userStatus;
}
