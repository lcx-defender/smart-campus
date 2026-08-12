package com.lcx.campus.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宿舍床位分页响应对象。
 */
@Data
public class DormBedVo {
    /**
     * 床位ID。
     */
    private Long bedId;

    /**
     * 房间ID。
     */
    private Long roomId;

    /**
     * 房间号。
     */
    private String roomNo;

    /**
     * 楼栋ID。
     */
    private Long buildingId;

    /**
     * 楼栋名称。
     */
    private String buildingName;

    /**
     * 校区名称。
     */
    private String campusName;

    /**
     * 床位号。
     */
    private Integer bedNo;

    /**
     * 学生用户ID。
     */
    private Long studentId;

    /**
     * 学号。
     */
    private String studentNo;

    /**
     * 学生姓名。
     */
    private String studentName;

    /**
     * 床位状态。
     */
    private Integer status;

    /**
     * 是否开放自选。
     */
    private String selfSelectEnabled;

    /**
     * 备注。
     */
    private String remark;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;
}
