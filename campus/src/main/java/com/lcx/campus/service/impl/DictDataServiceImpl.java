package com.lcx.campus.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lcx.campus.domain.po.DictData;
import com.lcx.campus.domain.query.DictDataQuery;
import com.lcx.campus.domain.vo.PageVo;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.DataOperationException;
import com.lcx.campus.exception.common.DuplicateDataException;
import com.lcx.campus.mapper.DictDataMapper;
import com.lcx.campus.mapper.DictTypeMapper;
import com.lcx.campus.service.IDictDataService;
import com.lcx.campus.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.lcx.campus.constant.RedisConstants.SYS_DICT_KEY;

/**
 * 字典数据服务实现。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Service
public class DictDataServiceImpl extends ServiceImpl<DictDataMapper, DictData> implements IDictDataService {

    @Resource
    private DictDataMapper dictDataMapper;

    @Resource
    private DictTypeMapper dictTypeMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public PageVo<DictData> pageList(DictDataQuery query) {
        Page<DictData> queryPage = query.toMpPage();
        Page<DictData> resPage = lambdaQuery()
                .eq(StringUtils.hasText(query.getDictType()), DictData::getDictType, query.getDictType())
                .eq(StringUtils.hasText(query.getDictStatus()), DictData::getDictStatus, query.getDictStatus())
                .like(StringUtils.hasText(query.getDictLabel()), DictData::getDictLabel, query.getDictLabel())
                .page(queryPage);
        return PageVo.of(resPage);
    }

    @Override
    public DictData getInfo(Long dictCode) {
        DictData dictData = dictDataMapper.selectById(dictCode);
        if (dictData == null) {
            throw new DataNotFoundException("数据字典不存在");
        }
        return dictData;
    }

    @Override
    public List<DictData> dictType(String dictType) {
        List<DictData> dictDataList = dictDataMapper.selectListByDictType(dictType);
        if (StringUtils.isEmpty(dictDataList)) {
            throw new DataNotFoundException("数据字典不存在");
        }
        return dictDataList;
    }

    @Override
    public boolean add(DictData dictData) {
        validateDictDataWritable(dictData, "新增");
        dictDataMapper.insert(dictData);
        refreshDictDataCache(dictData.getDictType());
        return true;
    }

    @Override
    public boolean updateDict(DictData dictData) {
        validateDictDataWritable(dictData, "修改");
        boolean isSuccess = updateById(dictData);
        if (!isSuccess) {
            throw new DataOperationException("修改失败");
        }
        refreshDictDataCache(dictData.getDictType());
        return true;
    }

    @Override
    public boolean deleteDictDataByIds(Long[] dictCodes) {
        for (Long dictCode : dictCodes) {
            DictData dictData = getInfo(dictCode);
            dictDataMapper.deleteById(dictCode);
            refreshDictDataCache(dictData.getDictType());
        }
        return true;
    }

    private void validateDictDataWritable(DictData dictData, String operationName) {
        if (isNotExistDictType(dictData.getDictType())) {
            throw new DataNotFoundException("字典类型不存在，" + operationName + "失败");
        }
        if (isExistDictData(dictData)) {
            throw new DuplicateDataException("字典数据已存在，" + operationName + "失败");
        }
    }

    private void refreshDictDataCache(String dictType) {
        List<DictData> dictDataList = dictDataMapper.selectListByDictType(dictType);
        stringRedisTemplate.opsForValue().set(SYS_DICT_KEY + dictType, JSON.toJSONString(dictDataList));
    }

    private boolean isNotExistDictType(String dictType) {
        return dictTypeMapper.selectByDictType(dictType) == null;
    }

    private boolean isExistDictData(DictData dictData) {
        DictData existingDictData = dictDataMapper.selectOne(
                lambdaQuery()
                        .eq(DictData::getDictType, dictData.getDictType())
                        .eq(DictData::getDictValue, dictData.getDictValue())
        );
        if (StringUtils.isNull(existingDictData)) {
            return false;
        }
        return !existingDictData.getDictCode().equals(dictData.getDictCode());
    }
}
