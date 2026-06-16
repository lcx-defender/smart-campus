package com.lcx.campus.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DormBedAssignmentRecordVo {
    private Long recordId;
    private Long studentId;
    private Long studentIdentityId;
    private String studentNo;
    private String studentName;
    private String grade;
    private Long instituteId;
    private Long majorId;
    private Integer operateType;
    private String batchNo;
    private Long fromBedId;
    private Long fromBuildingId;
    private String fromBuildingName;
    private Integer fromFloorNum;
    private String fromRoomNo;
    private Integer fromBedNo;
    private Long toBedId;
    private Long toBuildingId;
    private String toBuildingName;
    private Integer toFloorNum;
    private String toRoomNo;
    private Integer toBedNo;
    private String reason;
    private String operateBy;
    private LocalDateTime operateTime;
    private String remark;
}
