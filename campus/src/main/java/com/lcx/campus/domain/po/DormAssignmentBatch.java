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
 * 宿舍批量分配批次实体，记录一次批量分配任务的执行情况。
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dorm_assignment_batch")
public class DormAssignmentBatch implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 批次 ID。
     */
    @TableId(value = "batch_id", type = IdType.AUTO)
    private Long batchId;

    /**
     * 租户或学校 ID。
     */
    private Long tenantId;

    /**
     * 批次编号。
     */
    private String batchNo;

    /**
     * 批次名称。
     */
    private String batchName;

    /**
     * 适用年级。
     */
    private String grade;

    /**
     * 参与分配的学生数量。
     */
    private Integer studentCount;

    /**
     * 参与分配的床位数量。
     */
    private Integer bedCount;

    /**
     * 成功分配数量。
     */
    private Integer successCount;

    /**
     * 分配策略。
     */
    private String strategy;

    /**
     * 批次状态。
     */
    private String status;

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
