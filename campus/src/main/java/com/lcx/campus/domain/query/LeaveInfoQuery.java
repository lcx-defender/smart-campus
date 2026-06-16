package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 请假信息分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LeaveInfoQuery extends PageQuery {

    private Integer leaveType;
    private String applicant;
    private String approver;
    private Integer approvalStatus;
}
