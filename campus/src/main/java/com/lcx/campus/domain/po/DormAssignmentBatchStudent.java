package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 宿舍批量分配批次与学生关联实体。
 */
@Data
@Accessors(chain = true)
@TableName("dorm_assignment_batch_student")
public class DormAssignmentBatchStudent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 批次 ID。
     */
    private Long batchId;

    /**
     * 租户或学校 ID。
     */
    private Long tenantId;

    /**
     * 学生用户 ID。
     */
    private Long studentId;

    /**
     * 学生身份 ID。
     */
    private Long studentIdentityId;
}
