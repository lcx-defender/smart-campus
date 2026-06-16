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
 * 宿舍自选规则实体，定义学生可自选床位的范围与时间。
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_self_select_rule")
public class DormSelfSelectRule implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 规则 ID。
     */
    @TableId(value = "rule_id", type = IdType.AUTO)
    private Long ruleId;

    /**
     * 租户或学校 ID。
     */
    private Long tenantId;

    /**
     * 规则名称。
     */
    private String ruleName;

    /**
     * 适用年级。
     */
    private String grade;

    /**
     * 适用学院 ID。
     */
    private Long instituteId;

    /**
     * 适用专业 ID。
     */
    private Long majorId;

    /**
     * 自选开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 自选结束时间。
     */
    private LocalDateTime endTime;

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
