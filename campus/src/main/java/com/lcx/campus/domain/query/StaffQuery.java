package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 职工分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StaffQuery extends PageQuery {

    private Long universityId;
    private Long deptId;
    private String staffNo;
    private String staffName;
    private String staffType;
    private String position;
    private Integer positionStatus;
}
