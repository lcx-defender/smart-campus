package com.lcx.campus.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 宿舍楼栋入住统计响应对象。
 */
@Data
public class DormBuildingStatsVo {
    /**
     * 楼栋ID。
     */
    private Long buildingId;

    /**
     * 楼栋名称。
     */
    private String buildingName;

    /**
     * 房间数量。
     */
    private Long roomCount;

    /**
     * 总床位数量。
     */
    private Long totalBedCount;

    /**
     * 空闲床位数量。
     */
    private Long freeBedCount;

    /**
     * 已入住床位数量。
     */
    private Long occupiedBedCount;

    /**
     * 锁定床位数量。
     */
    private Long lockedBedCount;

    /**
     * 入住率。
     */
    private BigDecimal occupancyRate;
}
