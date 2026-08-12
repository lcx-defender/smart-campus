package com.lcx.campus.mapper;

import com.lcx.campus.domain.po.DictType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.DictTypeVo;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 字典类型表 Mapper 接口
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface DictTypeMapper extends BaseMapper<DictType> {

    DictType selectByDictType(String dictType);

    Page<DictTypeVo> selectTypePage(Page<DictTypeVo> page, @Param("query") DictTypeQuery query);
}
