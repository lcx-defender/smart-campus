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
 * 用户在租户下的身份信息。
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user_identity")
public class UserIdentity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 身份ID。
     */
    @TableId(value = "identity_id", type = IdType.AUTO)
    private Long identityId;

    /**
     * 用户ID。
     */
    private Long userId;

    /**
     * 租户ID，当前使用学校ID。
     */
    private Long tenantId;

    /**
     * 身份类型。
     */
    private String userType;

    /**
     * 对应身份档案主键。
     */
    private Long profileId;

    /**
     * 显示名称。
     */
    private String displayName;

    /**
     * 身份状态。
     */
    private String identityStatus;

    /**
     * 身份开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 身份结束时间。
     */
    private LocalDateTime endTime;

    /**
     * 是否默认身份。
     */
    private String isDefault;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;

    /**
     * 备注。
     */
    private String remark;
}
