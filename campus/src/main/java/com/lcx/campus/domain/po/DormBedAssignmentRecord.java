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
 * 宿舍床位分配记录实体，保存入住、调宿和退宿等操作流水。
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_bed_assignment_record")
public class DormBedAssignmentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录 ID。
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    /**
     * 学生用户 ID。
     */
    private Long studentId;

    /**
     * 学生身份 ID。
     */
    private Long studentIdentityId;

    /**
     * 租户或学校 ID。
     */
    private Long tenantId;

    /**
     * 操作类型。
     */
    private Integer operateType;

    /**
     * 批次编号。
     */
    private String batchNo;

    /**
     * 原床位 ID。
     */
    private Long fromBedId;

    /**
     * 目标床位 ID。
     */
    private Long toBedId;

    /**
     * 操作原因。
     */
    private String reason;

    /**
     * 操作人。
     */
    private String operateBy;

    /**
     * 操作时间。
     */
    private LocalDateTime operateTime;

    /**
     * 备注。
     */
    private String remark;
}
