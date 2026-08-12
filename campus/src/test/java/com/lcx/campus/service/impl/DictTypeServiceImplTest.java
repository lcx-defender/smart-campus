package com.lcx.campus.service.impl;

import com.lcx.campus.domain.dto.DictTypeSaveDto;
import com.lcx.campus.domain.vo.DictTypeVo;
import com.lcx.campus.service.IDictTypeService;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictTypeServiceImplTest {

    @Test
    void typeServiceExposesDtoBasedCrudAndNeverScansRedisKeys() throws Exception {
        assertTrue(IDictTypeService.class.getMethod("add", DictTypeSaveDto.class).getReturnType().equals(void.class));
        assertTrue(IDictTypeService.class.getMethod("update", DictTypeSaveDto.class).getReturnType().equals(void.class));
        assertTrue(IDictTypeService.class.getMethod("delete", Long[].class).getReturnType().equals(void.class));
        assertTrue(IDictTypeService.class.getMethod("pageList", com.lcx.campus.domain.query.DictTypeQuery.class)
                .getGenericReturnType().getTypeName().contains(DictTypeVo.class.getName()));

        String source = Files.readString(Path.of("src/main/java/com/lcx/campus/service/impl/DictTypeServiceImpl.java"));
        assertFalse(source.contains(".keys("));
        assertTrue(source.contains("toLowerCase"));
        assertTrue(source.contains("countByDictType"));
        assertTrue(source.contains("@Transactional"));
    }
}
