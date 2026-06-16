package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 身份与角色关联关系。
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_identity_role")
public class IdentityRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 身份ID。
     */
    private Long identityId;

    /**
     * 租户ID。
     */
    private Long tenantId;

    /**
     * 用户ID。
     */
    private Long userId;

    /**
     * 角色ID。
     */
    private Long roleId;
}
