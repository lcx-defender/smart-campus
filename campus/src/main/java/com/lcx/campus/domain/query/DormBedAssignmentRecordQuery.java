package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 宿舍床位分配记录查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DormBedAssignmentRecordQuery extends PageQuery {
    /**
     * 租户ID。
     */
    private Long tenantId;

    /**
     * 学生用户ID。
     */
    private Long studentId;

    /**
     * 学生学号或姓名关键字。
     */
    private String studentKeyword;

    /**
     * 操作类型。
     */
    private Integer operateType;

    /**
     * 批次编号。
     */
    private String batchNo;

    /**
     * 楼栋ID。
     */
    private Long buildingId;

    /**
     * 楼层号。
     */
    private Integer floorNum;

    /**
     * 房间ID。
     */
    private Long roomId;

    /**
     * 年级。
     */
    private String grade;

    /**
     * 学院ID。
     */
    private Long instituteId;

    /**
     * 专业ID。
     */
    private Long majorId;

    /**
     * 操作人。
     */
    private String operateBy;

    /**
     * 查询开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 查询结束时间。
     */
    private LocalDateTime endTime;
}
