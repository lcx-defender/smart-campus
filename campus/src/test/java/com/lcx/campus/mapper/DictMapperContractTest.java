package com.lcx.campus.mapper;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictMapperContractTest {

    @Test
    void mapperXmlUsesExplicitColumnsCountsDataAndFiltersEnabledOptions() throws IOException {
        String typeXml = readMapper("DictTypeMapper.xml");
        String dataXml = readMapper("DictDataMapper.xml");

        assertTrue(typeXml.contains("selecttypepage"));
        assertTrue(typeXml.contains("datacount"));
        assertTrue(typeXml.contains("count(d.dict_code)"));
        assertFalse(typeXml.contains("select *"));

        assertTrue(dataXml.contains("selectenabledoptions"));
        assertTrue(dataXml.contains("join sys_dict_type"));
        assertTrue(dataXml.contains("t.status = 1"));
        assertTrue(dataXml.contains("d.dict_status = 1"));
        assertTrue(dataXml.contains("order by d.dict_sort asc, d.dict_code asc"));
        assertTrue(dataXml.contains("countbydicttype"));
        assertFalse(dataXml.contains("select *"));
    }

    @Test
    void dataSaveDtoRejectsDictionaryValuesAboveTinyintRange() throws Exception {
        Class<?> dtoType = Class.forName("com.lcx.campus.domain.dto.DictDataSaveDto");
        Object dto = dtoType.getConstructor().newInstance();
        dtoType.getMethod("setDictLabel", String.class).invoke(dto, "测试");
        dtoType.getMethod("setDictType", String.class).invoke(dto, "test_type");
        dtoType.getMethod("setDictValue", Integer.class).invoke(dto, 256);
        dtoType.getMethod("setDictSort", Integer.class).invoke(dto, 0);

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            assertTrue(validator.validate(dto).stream()
                    .anyMatch(violation -> "dictValue".equals(violation.getPropertyPath().toString())));
        }
    }

    private String readMapper(String fileName) throws IOException {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        return Files.readString(current.resolve("src/main/resources/mapper").resolve(fileName))
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }
}
