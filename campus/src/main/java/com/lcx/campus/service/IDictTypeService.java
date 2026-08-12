package com.lcx.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lcx.campus.domain.po.DictType;
import com.lcx.campus.domain.dto.DictTypeSaveDto;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.DictTypeVo;
import com.lcx.campus.domain.vo.PageVo;

import java.util.List;

/**
 * 字典类型服务。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public interface IDictTypeService extends IService<DictType> {

    PageVo<DictTypeVo> pageList(DictTypeQuery query);

    DictType getInfo(Long dictId);

    void add(DictTypeSaveDto dto);

    void update(DictTypeSaveDto dto);

    void delete(Long[] dictIds);

    List<DictType> options();

    boolean addDictType(DictType dictType);

    void refreshCache();

    void loadingDictCache();
}
