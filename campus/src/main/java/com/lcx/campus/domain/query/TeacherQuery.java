package com.lcx.campus.domain.query;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教师分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TeacherQuery extends PageQuery {

    private String teacherName;
    private Long deptId;
    private Integer positionStatus;
    private String title;
}
