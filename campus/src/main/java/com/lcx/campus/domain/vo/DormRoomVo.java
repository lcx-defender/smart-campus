package com.lcx.campus.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DormRoomVo {
    private Long roomId;
    private Long buildingId;
    private String buildingName;
    private String campusName;
    private Integer floorNum;
    private String roomNo;
    private Integer roomType;
    private String status;
    private String remark;
    private LocalDateTime createTime;
}
