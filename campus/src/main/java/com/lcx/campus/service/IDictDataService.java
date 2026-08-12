package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.dto.DictDataSaveDto;
import com.lcx.campus.domain.query.DictDataQuery;
import com.lcx.campus.domain.vo.DictOptionVo;
import com.lcx.campus.domain.vo.PageVo;

import java.util.List;

/**
 * 字典数据服务。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface IDictDataService extends IService<DictData> {

    PageVo<DictData> pageList(DictDataQuery query);

    DictData getInfo(Long dictCode);

    /**
     * 根据字典类型查询字典数据。
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     */
    List<DictOptionVo> getEnabledOptions(String dictType);

    /**
     * 兼容现有控制器，任务 6 切换 REST 契约后移除。
     */
    List<DictOptionVo> dictType(String dictType);

    void add(DictDataSaveDto dto);

    void update(DictDataSaveDto dto);

    void delete(Long[] dictCodes);

    boolean add(DictData dictData);

    boolean updateDict(DictData dictData);

    boolean deleteDictDataByIds(Long[] dictCodes);
}
