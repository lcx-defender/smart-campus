package com.lcx.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.domain.po.DormBed;
import com.lcx.campus.domain.query.DormBedQuery;
import com.lcx.campus.domain.vo.DormBedVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 宿舍床位表 Mapper 接口
 * </p>
 *
 * @author 刘传星
 * @since 2026-03-15
 */
public interface DormBedMapper extends BaseMapper<DormBed> {

    Page<DormBedVo> selectBedPage(Page<DormBedVo> page, @Param("query") DormBedQuery query);

    Page<DormBedVo> selectSelfSelectableBedPage(Page<DormBedVo> page,
                                                @Param("query") DormBedQuery query,
                                                @Param("buildingIds") List<Long> buildingIds,
                                                @Param("roomIds") List<Long> roomIds);
}
