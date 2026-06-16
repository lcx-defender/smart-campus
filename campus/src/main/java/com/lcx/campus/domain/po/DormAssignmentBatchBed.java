package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 宿舍批量分配批次与床位关联实体。
 */
@Data
@Accessors(chain = true)
@TableName("dorm_assignment_batch_bed")
public class DormAssignmentBatchBed implements Serializable {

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
     * 床位 ID。
     */
    private Long bedId;
}
