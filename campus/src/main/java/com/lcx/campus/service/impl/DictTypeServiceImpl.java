package com.lcx.campus.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.po.DictType;
import com.lcx.campus.domain.query.DictTypeQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.enums.DictStatus;
import com.lcx.campus.exception.common.DuplicateDataException;
import com.lcx.campus.mapper.DictDataMapper;
import com.lcx.campus.mapper.DictTypeMapper;
import com.lcx.campus.service.IDictTypeService;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static com.lcx.campus.constant.RedisConstants.SYS_DICT_KEY;

/**
 * 字典类型服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class DictTypeServiceImpl extends ServiceImpl<DictTypeMapper, DictType> implements IDictTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private DictDataMapper dictDataMapper;

    @Override
    public PageVo<DictType> pageList(DictTypeQuery query) {
        Page<DictType> dictPage = query.toMpPage();
        Page<DictType> page = lambdaQuery()
                .like(StringUtils.hasText(query.getDictName()), DictType::getDictName, query.getDictName())
                .like(StringUtils.hasText(query.getDictType()), DictType::getDictType, query.getDictType())
                .page(dictPage);
        return PageVo.of(page);
    }

    @Override
    public boolean addDictType(DictType dictType) {
        if (isExist(dictType)) {
            throw new DuplicateDataException("字典类型已存在");
        }
        dictType.setCreateTime(LocalDateTime.now());
        return save(dictType);
    }

    @Override
    public void refreshCache() {
        clearDictCache();
        loadingDictCache();
    }

    @Override
    public void loadingDictCache() {
        List<DictType> dictTypes = list();
        for (DictType dictType : dictTypes) {
            String type = dictType.getDictType();
            Integer dictStatus = DictStatus.NORMAL.getCode();
            List<DictData> dictDataList = dictDataMapper.selectListByDictTypeWithStatus(type, dictStatus);
            stringRedisTemplate.opsForValue().set(SYS_DICT_KEY + type, JSON.toJSONString(dictDataList));
        }
    }

    @Override
    public void clearDictCache() {
        Set<String> keys = stringRedisTemplate.keys(SYS_DICT_KEY + "*");
        if (keys != null) {
            keys.forEach(key -> stringRedisTemplate.delete(key));
        }
    }

    private boolean isExist(DictType dictType) {
        return lambdaQuery()
                .eq(DictType::getDictName, dictType.getDictName())
                .or()
                .eq(DictType::getDictType, dictType.getDictType())
                .count() > 0;
    }
}
