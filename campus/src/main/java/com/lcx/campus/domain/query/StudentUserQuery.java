package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 学生用户分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StudentUserQuery extends PersonUserQuery {

    private String studentId;
    private String studentName;
    private String currentGrade;
    private LocalDateTime admitTime;
    private LocalDateTime graduateTime;
    private Integer academicStatus;
    private String highSchool;
    private String homeAddress;
}
