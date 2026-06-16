package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.DictType;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.PageVo;

/**
 * 字典类型服务。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface IDictTypeService extends IService<DictType> {

    PageVo<DictType> pageList(DictTypeQuery query);

    boolean addDictType(DictType dictType);

    void refreshCache();

    void loadingDictCache();

    void clearDictCache();
}
