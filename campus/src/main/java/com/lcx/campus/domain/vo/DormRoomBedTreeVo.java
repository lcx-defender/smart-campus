package com.lcx.campus.domain.vo;

import com.lcx.campus.domain.po.DormRoom;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DormRoomBedTreeVo {
    private DormRoom room;
    private List<DormBedVo> beds = new ArrayList<>();
}
