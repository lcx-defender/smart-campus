package com.lcx.campus.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.dto.DictTypeSaveDto;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.po.DictType;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.DictTypeVo;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.enums.DictStatus;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DuplicateDataException;
import com.lcx.campus.exception.common.ForbiddenOperationException;
import com.lcx.campus.mapper.DictDataMapper;
import com.lcx.campus.mapper.DictTypeMapper;
import com.lcx.campus.service.DictCacheService;
import com.lcx.campus.service.IDictTypeService;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 字典类型服务实现。
 */
@Slf4j
@Service
public class DictTypeServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements IDictTypeService {

    private final DictTypeMapper dictTypeMapper;
    private final DictDataMapper dictDataMapper;
    private final DictCacheService dictCacheService;

    public DictTypeServiceImpl(DictTypeMapper dictTypeMapper, DictDataMapper dictDataMapper,
                               DictCacheService dictCacheService) {
        this.dictTypeMapper = dictTypeMapper;
        this.dictDataMapper = dictDataMapper;
        this.dictCacheService = dictCacheService;
    }

    @Override
    public PageVo<DictTypeVo> pageList(DictTypeQuery query) {
        Page<DictTypeVo> page = query.toMpPage();
        return PageVo.of(dictTypeMapper.selectTypePage(page, query));
    }

    @Override
    public DictType getInfo(Long dictId) {
        DictType dictType = getById(dictId);
        if (dictType == null) {
            throw new DataNotFoundException("字典类型不存在");
        }
        return dictType;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(DictTypeSaveDto dto) {
        String code = normalize(dto.getDictType());
        ensureUnique(code, null);
        DictType entity = new DictType();
        copy(dto, entity, code);
        entity.setCreateBy(currentUsername());
        entity.setCreateTime(LocalDateTime.now());
        save(entity);
        dictCacheService.evict(code);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DictTypeSaveDto dto) {
        if (dto.getDictId() == null) {
            throw new DataNotFoundException("字典类型主键不能为空");
        }
        DictType old = getInfo(dto.getDictId());
        String oldCode = old.getDictType();
        String newCode = normalize(dto.getDictType());
        ensureUnique(newCode, old.getDictId());
        copy(dto, old, newCode);
        old.setUpdateBy(currentUsername());
        old.setUpdateTime(LocalDateTime.now());
        updateById(old);
        if (!oldCode.equals(newCode)) {
            dictDataMapper.update(null, Wrappers.<DictData>lambdaUpdate()
                    .eq(DictData::getDictType, oldCode)
                    .set(DictData::getDictType, newCode));
        }
        dictCacheService.evictAll(List.of(oldCode, newCode));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] dictIds) {
        List<String> codes = Arrays.stream(dictIds).map(this::getInfo).map(DictType::getDictType).toList();
        for (String code : codes) {
            if (dictDataMapper.countByDictType(code) > 0) {
                throw new ForbiddenOperationException("字典类型存在数据项，不能删除");
            }
        }
        removeBatchByIds(Arrays.asList(dictIds));
        dictCacheService.evictAll(codes);
    }

    @Override
    public List<DictType> options() {
        return lambdaQuery().eq(DictType::getStatus, DictStatus.NORMAL.getCode())
                .orderByAsc(DictType::getDictName).list();
    }

    @Override
    public boolean addDictType(DictType dictType) {
        DictTypeSaveDto dto = new DictTypeSaveDto();
        dto.setDictName(dictType.getDictName());
        dto.setDictType(dictType.getDictType());
        dto.setStatus(dictType.getStatus() == null ? DictStatus.NORMAL.getCode() : dictType.getStatus());
        dto.setRemark(dictType.getRemark());
        add(dto);
        return true;
    }

    @Override
    public void refreshCache() {
        List<String> codes = list().stream().map(DictType::getDictType).toList();
        dictCacheService.evictAll(codes);
        loadingDictCache();
    }

    @Override
    public void loadingDictCache() {
        for (DictType type : options()) {
            try {
                dictCacheService.put(type.getDictType(), dictDataMapper.selectEnabledOptions(type.getDictType()));
            } catch (RuntimeException exception) {
                log.warn("预热字典缓存失败，dictType={}", type.getDictType(), exception);
            }
        }
    }

    @PostConstruct
    public void warmUpOnStartup() {
        try {
            loadingDictCache();
        } catch (RuntimeException exception) {
            log.warn("字典缓存启动预热失败，不影响应用启动", exception);
        }
    }

    private void ensureUnique(String code, Long excludeId) {
        DictType existing = dictTypeMapper.selectByDictType(code);
        if (existing != null && !existing.getDictId().equals(excludeId)) {
            throw new DuplicateDataException("字典类型已存在");
        }
    }

    private String normalize(String code) {
        return code.trim().toLowerCase(Locale.ROOT);
    }

    private void copy(DictTypeSaveDto dto, DictType entity, String code) {
        entity.setDictName(dto.getDictName().trim());
        entity.setDictType(code);
        entity.setStatus(dto.getStatus());
        entity.setRemark(dto.getRemark());
    }

    private String currentUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (RuntimeException ignored) {
            return "system";
        }
    }
}
