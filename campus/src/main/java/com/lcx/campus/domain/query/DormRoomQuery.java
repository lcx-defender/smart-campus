package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍房间分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DormRoomQuery extends PageQuery {
    /**
     * 高校ID。
     */
    private Long universityId;

    /**
     * 楼栋ID。
     */
    private Long buildingId;

    /**
     * 楼层号。
     */
    private Integer floorNum;

    /**
     * 房间号。
     */
    private String roomNo;

    /**
     * 房间容量。
     */
    private Integer roomType;

    /**
     * 房间状态。
     */
    private Integer status;
}
