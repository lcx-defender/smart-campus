package com.lcx.campus.ai.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiEnumFieldContractTest {

    private static final Set<String> ENUM_CODE_FIELD_NAMES = Set.of(
            "status", "stage", "jobStatus", "messageStatus", "conversationStatus",
            "documentStatus", "knowledgeBaseStatus");

    @Test
    void enumFacingTransportAndPersistenceFieldsUseInteger() throws ClassNotFoundException {
        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(
                "com\\.lcx\\.campus\\.ai\\.(api|application|infrastructure\\.persistence)\\..*")));

        for (BeanDefinition candidate : scanner.findCandidateComponents("com.lcx.campus.ai")) {
            Class<?> type = Class.forName(candidate.getBeanClassName());
            assertIntegerEnumFields(type);
        }
    }

    private void assertIntegerEnumFields(Class<?> type) {
        List<Field> enumFields = List.of(type.getDeclaredFields()).stream()
                .filter(field -> !Modifier.isStatic(field.getModifiers()))
                .filter(field -> ENUM_CODE_FIELD_NAMES.contains(field.getName()))
                .toList();

        for (Field field : enumFields) {
            assertEquals(Integer.class, field.getType(),
                    () -> type.getName() + "." + field.getName() + " 必须使用 Integer");
        }
    }
}
