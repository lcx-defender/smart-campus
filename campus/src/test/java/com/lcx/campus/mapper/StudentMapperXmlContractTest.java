package com.lcx.campus.mapper;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentMapperXmlContractTest {

    @Test
    void studentUserPageCurrentGradeConditionUsesStudentUserPrefix() throws IOException {
        String xml = Files.readString(Path.of("src/main/resources/mapper/StudentMapper.xml"));

        assertFalse(xml.contains("studentUser.currentGrade != null and currentGrade != ''"));
        assertTrue(xml.contains("studentUser.currentGrade != null and studentUser.currentGrade != ''"));
    }
}
