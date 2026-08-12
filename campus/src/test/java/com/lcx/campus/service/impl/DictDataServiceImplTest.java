package com.lcx.campus.service.impl;

import com.lcx.campus.domain.dto.DictDataSaveDto;
import com.lcx.campus.domain.vo.DictOptionVo;
import com.lcx.campus.service.IDictDataService;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictDataServiceImplTest {

    @Test
    void dataServiceUsesDtoCrudAndLightweightBusinessOptions() throws Exception {
        assertTrue(IDictDataService.class.getMethod("add", DictDataSaveDto.class).getReturnType().equals(void.class));
        assertTrue(IDictDataService.class.getMethod("update", DictDataSaveDto.class).getReturnType().equals(void.class));
        assertTrue(IDictDataService.class.getMethod("delete", Long[].class).getReturnType().equals(void.class));
        assertTrue(IDictDataService.class.getMethod("getEnabledOptions", String.class)
                .getGenericReturnType().getTypeName().equals("java.util.List<" + DictOptionVo.class.getName() + ">"));

        String source = Files.readString(Path.of("src/main/java/com/lcx/campus/service/impl/DictDataServiceImpl.java"));
        assertTrue(source.contains("Collections.emptyList()"));
        assertTrue(source.contains("dictCacheService.get"));
        assertTrue(source.contains("dictCacheService.evict"));
        assertTrue(source.contains("set(DictData::getIsDefault, 0)"));
        assertFalse(source.contains("StringRedisTemplate"));
        assertFalse(source.contains("BeanUtil.copyProperties"));
    }
}
