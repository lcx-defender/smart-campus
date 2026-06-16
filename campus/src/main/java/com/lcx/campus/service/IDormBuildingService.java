package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.DormBuilding;
import com.lcx.campus.domain.query.DormBuildingQuery;
import com.lcx.campus.domain.vo.DormBuildingStatsVo;
import com.lcx.campus.domain.vo.DormBuildingTreeVo;
import com.lcx.campus.domain.vo.PageVo;

public interface IDormBuildingService extends IService<DormBuilding> {

    PageVo<DormBuilding> pageList(DormBuildingQuery buildingQuery);

    DormBuilding getAccessibleBuilding(Long buildingId);

    boolean addBuilding(DormBuilding building);

    boolean updateBuilding(DormBuilding building);

    DormBuildingStatsVo getBuildingStats(Long buildingId);

    DormBuildingTreeVo getBuildingTree(Long buildingId);

    boolean deleteBuildings(Long[] buildingIds);
}
