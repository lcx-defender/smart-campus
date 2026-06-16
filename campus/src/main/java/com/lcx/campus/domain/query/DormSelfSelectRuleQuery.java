package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍自选规则分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DormSelfSelectRuleQuery extends PageQuery {

    private String grade;
    private Long instituteId;
    private Long majorId;
}
