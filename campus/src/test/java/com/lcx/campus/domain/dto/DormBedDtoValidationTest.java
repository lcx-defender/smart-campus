package com.lcx.campus.domain.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DormBedDtoValidationTest {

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
    void assignRequiresStudentAndBed() {
        DormBedAssignDto dto = new DormBedAssignDto();

        Set<ConstraintViolation<DormBedAssignDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(hasPropertyViolation(violations, "studentId"));
        assertTrue(hasPropertyViolation(violations, "bedId"));
    }

    @Test
    void batchAssignRequiresStudentsAndCandidateBeds() {
        DormBedBatchAssignDto dto = new DormBedBatchAssignDto();
        dto.setStudentIds(Collections.emptyList());
        dto.setBedIds(Collections.emptyList());

        Set<ConstraintViolation<DormBedBatchAssignDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(hasPropertyViolation(violations, "studentIds"));
        assertTrue(hasPropertyViolation(violations, "bedIds"));
    }

    @Test
    void changeRequiresReasonAndTargetBed() {
        DormBedChangeDto dto = new DormBedChangeDto();
        dto.setStudentId(1001L);
        dto.setReason(" ");

        Set<ConstraintViolation<DormBedChangeDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(hasPropertyViolation(violations, "targetBedId"));
        assertTrue(hasPropertyViolation(violations, "reason"));
    }

    @Test
    void selfSelectOpeningRequiresBedIds() {
        DormBedOpenSelfSelectDto dto = new DormBedOpenSelfSelectDto();
        dto.setBedIds(Collections.emptyList());

        Set<ConstraintViolation<DormBedOpenSelfSelectDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(hasPropertyViolation(violations, "bedIds"));
    }

    @Test
    void batchGenerateRequiresRoomId() {
        DormBedGenerateDto dto = new DormBedGenerateDto();

        Set<ConstraintViolation<DormBedGenerateDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(hasPropertyViolation(violations, "roomId"));
    }

    private static boolean hasPropertyViolation(Set<? extends ConstraintViolation<?>> violations, String property) {
        return violations.stream()
                .anyMatch(violation -> property.equals(violation.getPropertyPath().toString()));
    }
}
