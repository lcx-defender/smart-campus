package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 教师用户分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TeacherUserQuery extends PersonUserQuery {

    private String teacherId;
    private String teacherName;
    private String title;
    private String office;
    private LocalDateTime admitTime;
    private Integer positionStatus;
}
