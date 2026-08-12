package com.lcx.campus.mapper;

import com.lcx.campus.domain.po.DictData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 字典数据表 Mapper 接口
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface DictDataMapper extends BaseMapper<DictData> {

    String DICT_DATA_COLUMNS = """
            dict_code, dict_label, dict_value, dict_type, css_class, list_class, is_default,
            dict_status, create_by, create_time, update_by, update_time, remark
            """;

    @Select("SELECT " + DICT_DATA_COLUMNS + " FROM sys_dict_data WHERE dict_type = #{dictType}")
    List<DictData> selectListByDictType(String dictType);

    @Select("SELECT " + DICT_DATA_COLUMNS + " FROM sys_dict_data WHERE dict_type = #{type} AND dict_status = #{dictStatus}")
    List<DictData> selectListByDictTypeWithStatus(String type, Integer dictStatus);
}
