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
 * 职工信息。
 *
 * <p>用于宿管、后勤、安保、行政等非教师身份。</p>
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("staff")
public class Staff implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 职工ID。
     */
    @TableId(value = "staff_id", type = IdType.AUTO)
    private Long staffId;

    /**
     * 用户ID。
     */
    private Long userId;

    /**
     * 身份ID。
     */
    private Long identityId;

    /**
     * 租户ID，当前使用学校ID。
     */
    private Long tenantId;

    /**
     * 职工编号。
     */
    private String staffNo;

    /**
     * 职工姓名。
     */
    private String staffName;

    /**
     * 所属高校ID。
     */
    private Long universityId;

    /**
     * 所属部门ID。
     */
    private Long deptId;

    /**
     * 职工类型。
     */
    private String staffType;

    /**
     * 职位。
     */
    private String position;

    /**
     * 在职状态。
     */
    private Integer positionStatus;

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
