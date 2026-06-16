package com.lcx.campus.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DormFloorVo {
    private Integer floorNum;
    private List<DormRoomBedTreeVo> rooms = new ArrayList<>();
}
