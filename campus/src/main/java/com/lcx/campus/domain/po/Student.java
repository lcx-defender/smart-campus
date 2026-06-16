package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生信息。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("student")
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID，逻辑外键。
     */
    @TableId(value = "user_id", type = IdType.INPUT)
    private Long userId;

    /**
     * 身份ID。
     */
    private Long identityId;

    /**
     * 租户ID，当前使用学校ID。
     */
    private Long tenantId;

    /**
     * 学号。
     */
    private String studentId;

    /**
     * 学生姓名。
     */
    private String studentName;

    /**
     * 部门查询条件，不映射数据库字段。
     */
    @TableField(exist = false)
    private Long deptId;

    /**
     * 学校ID。
     */
    private Long universityId;

    /**
     * 学院ID。
     */
    private Long instituteId;

    /**
     * 专业ID。
     */
    private Long majorId;

    /**
     * 班级ID。
     */
    private Long classId;

    /**
     * 当前年级。
     */
    private String currentGrade;

    /**
     * 入学时间。
     */
    private LocalDateTime admitTime;

    /**
     * 毕业时间。
     */
    private LocalDateTime graduateTime;

    /**
     * 政治面貌。
     */
    private String politicalStatus;

    /**
     * 民族。
     */
    private String ethnic;

    /**
     * 学籍状态，取值来自数据字典。
     */
    private Integer academicStatus;

    /**
     * 毕业高中。
     */
    private String highSchool;

    /**
     * 家庭住址。
     */
    private String homeAddress;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;

    /**
     * 备注。
     */
    private String remark;
}
