package com.lcx.campus.domain.dto;

import com.lcx.campus.domain.po.Teacher;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeacherUserValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void addTeacherRequiresTeacherId() {
        TeacherUser teacherUser = new TeacherUser();
        teacherUser.setTeacherId(" ");
        teacherUser.setTeacherName("刘小星");
        teacherUser.setDeptId(1L);

        Set<ConstraintViolation<TeacherUser>> violations = validator.validate(teacherUser, Teacher.addTeacher.class);

        assertFalse(violations.isEmpty());
        assertTrue(hasPropertyViolation(violations, "teacherId"));
    }

    private static boolean hasPropertyViolation(Set<? extends ConstraintViolation<?>> violations, String property) {
        return violations.stream()
                .anyMatch(violation -> property.equals(violation.getPropertyPath().toString()));
    }
}
