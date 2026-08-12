package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.dto.DictDataSaveDto;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.query.DictDataQuery;
import com.lcx.campus.domain.vo.DictOptionVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DuplicateDataException;
import com.lcx.campus.mapper.DictDataMapper;
import com.lcx.campus.mapper.DictTypeMapper;
import com.lcx.campus.service.DictCacheService;
import com.lcx.campus.service.IDictDataService;
import com.lcx.campus.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 字典数据服务实现。
 */
@Service
public class DictDataServiceImpl extends ServiceImpl<DictDataMapper, DictData> implements IDictDataService {

    private final DictDataMapper dictDataMapper;
    private final DictTypeMapper dictTypeMapper;
    private final DictCacheService dictCacheService;

    public DictDataServiceImpl(DictDataMapper dictDataMapper, DictTypeMapper dictTypeMapper,
                               DictCacheService dictCacheService) {
        this.dictDataMapper = dictDataMapper;
        this.dictTypeMapper = dictTypeMapper;
        this.dictCacheService = dictCacheService;
    }

    @Override
    public PageVo<DictData> pageList(DictDataQuery query) {
        Page<DictData> page = query.toMpPage();
        return PageVo.of(dictDataMapper.selectDataPage(page, query));
    }

    @Override
    public DictData getInfo(Long dictCode) {
        DictData data = getById(dictCode);
        if (data == null) {
            throw new DataNotFoundException("字典数据不存在");
        }
        return data;
    }

    @Override
    public List<DictOptionVo> getEnabledOptions(String dictType) {
        if (dictTypeMapper.selectByDictType(dictType) == null) {
            return Collections.emptyList();
        }
        return dictCacheService.get(dictType).orElseGet(() -> {
            List<DictOptionVo> options = dictDataMapper.selectEnabledOptions(dictType);
            List<DictOptionVo> result = options == null ? Collections.emptyList() : options;
            dictCacheService.put(dictType, result);
            return result;
        });
    }

    @Override
    public List<DictOptionVo> dictType(String dictType) {
        return getEnabledOptions(dictType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(DictDataSaveDto dto) {
        validateType(dto.getDictType());
        ensureUnique(dto.getDictType(), dto.getDictValue(), null);
        resetOtherDefaults(dto, null);
        DictData entity = new DictData();
        copy(dto, entity);
        entity.setCreateBy(currentUsername());
        entity.setCreateTime(LocalDateTime.now());
        save(entity);
        dictCacheService.evict(dto.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DictDataSaveDto dto) {
        if (dto.getDictCode() == null) {
            throw new DataNotFoundException("字典编码不能为空");
        }
        DictData old = getInfo(dto.getDictCode());
        String oldType = old.getDictType();
        validateType(dto.getDictType());
        ensureUnique(dto.getDictType(), dto.getDictValue(), old.getDictCode());
        resetOtherDefaults(dto, old.getDictCode());
        copy(dto, old);
        old.setUpdateBy(currentUsername());
        old.setUpdateTime(LocalDateTime.now());
        updateById(old);
        dictCacheService.evictAll(List.of(oldType, dto.getDictType()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] dictCodes) {
        Set<String> types = new LinkedHashSet<>();
        Arrays.stream(dictCodes).map(this::getInfo).map(DictData::getDictType).forEach(types::add);
        removeBatchByIds(Arrays.asList(dictCodes));
        dictCacheService.evictAll(types);
    }

    @Override
    public boolean add(DictData dictData) {
        add(toDto(dictData));
        return true;
    }

    @Override
    public boolean updateDict(DictData dictData) {
        update(toDto(dictData));
        return true;
    }

    @Override
    public boolean deleteDictDataByIds(Long[] dictCodes) {
        delete(dictCodes);
        return true;
    }

    private void validateType(String dictType) {
        if (dictTypeMapper.selectByDictType(dictType) == null) {
            throw new DataNotFoundException("字典类型不存在");
        }
    }

    private void ensureUnique(String dictType, Integer value, Long excludeCode) {
        long count = lambdaQuery().eq(DictData::getDictType, dictType)
                .eq(DictData::getDictValue, value)
                .ne(excludeCode != null, DictData::getDictCode, excludeCode).count();
        if (count > 0) {
            throw new DuplicateDataException("字典数据已存在");
        }
    }

    private void resetOtherDefaults(DictDataSaveDto dto, Long excludeCode) {
        if (Integer.valueOf(1).equals(dto.getIsDefault())) {
            update(Wrappers.<DictData>lambdaUpdate()
                    .eq(DictData::getDictType, dto.getDictType())
                    .ne(excludeCode != null, DictData::getDictCode, excludeCode)
                    .set(DictData::getIsDefault, 0));
        }
    }

    private void copy(DictDataSaveDto dto, DictData entity) {
        entity.setDictSort(dto.getDictSort());
        entity.setDictLabel(dto.getDictLabel().trim());
        entity.setDictValue(dto.getDictValue());
        entity.setDictType(dto.getDictType());
        entity.setListClass(dto.getListClass());
        entity.setIsDefault(dto.getIsDefault());
        entity.setDictStatus(dto.getDictStatus());
        entity.setRemark(dto.getRemark());
    }

    private DictDataSaveDto toDto(DictData data) {
        DictDataSaveDto dto = new DictDataSaveDto();
        dto.setDictCode(data.getDictCode());
        dto.setDictSort(data.getDictSort() == null ? 0 : data.getDictSort());
        dto.setDictLabel(data.getDictLabel());
        dto.setDictValue(data.getDictValue());
        dto.setDictType(data.getDictType());
        dto.setListClass(data.getListClass());
        dto.setIsDefault(data.getIsDefault() == null ? 0 : data.getIsDefault());
        dto.setDictStatus(data.getDictStatus() == null ? 1 : data.getDictStatus());
        dto.setRemark(data.getRemark());
        return dto;
    }

    private String currentUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (RuntimeException ignored) {
            return "system";
        }
    }
}
