package com.lcx.campus.domain.vo;

import com.lcx.campus.domain.po.DormBuilding;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DormBuildingTreeVo {
    private DormBuilding building;
    private List<DormFloorVo> floors = new ArrayList<>();
}
