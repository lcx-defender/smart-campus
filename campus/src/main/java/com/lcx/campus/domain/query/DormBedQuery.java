package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍床位分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DormBedQuery extends PageQuery {
    /**
     * 高校ID。
     */
    private Long universityId;

    /**
     * 楼栋ID。
     */
    private Long buildingId;

    /**
     * 房间ID。
     */
    private Long roomId;

    /**
     * 床位号。
     */
    private Integer bedNo;

    /**
     * 学生用户ID。
     */
    private Long studentId;

    /**
     * 学生学号或姓名关键字。
     */
    private String studentKeyword;

    /**
     * 床位状态。
     */
    private Integer status;

    /**
     * 是否开放自选。
     */
    private String selfSelectEnabled;
}
