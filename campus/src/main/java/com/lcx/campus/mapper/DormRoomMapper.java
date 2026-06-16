package com.lcx.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.domain.po.DormRoom;
import com.lcx.campus.domain.query.DormRoomQuery;
import com.lcx.campus.domain.vo.DormRoomVo;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 宿舍房间表 Mapper 接口
 * </p>
 *
 * @author 刘传星
 * @since 2026-03-15
 */
public interface DormRoomMapper extends BaseMapper<DormRoom> {

    Page<DormRoomVo> selectRoomPage(Page<DormRoomVo> page, @Param("query") DormRoomQuery query);
}
