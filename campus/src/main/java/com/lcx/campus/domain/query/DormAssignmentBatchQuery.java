package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍自动分配批次分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DormAssignmentBatchQuery extends PageQuery {

    private String batchName;
}
