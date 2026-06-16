package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 教师信息。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("teacher")
public class Teacher implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID，逻辑外键。
     */
    @TableId(value = "user_id", type = IdType.INPUT)
    @NotNull(groups = {addTeacher.class, updateInfo.class}, message = "用户ID不能为空")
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
     * 教师工号。
     */
    @NotBlank(groups = {addTeacher.class}, message = "教师工号不能为空")
    private String teacherId;

    /**
     * 教师姓名。
     */
    @NotNull(groups = {addTeacher.class}, message = "教师姓名不能为空")
    private String teacherName;

    /**
     * 所属部门ID。
     */
    @NotNull(groups = {addTeacher.class}, message = "部门ID不能为空")
    private Long deptId;

    /**
     * 职称。
     */
    private String title;

    /**
     * 办公室。
     */
    private String office;

    /**
     * 入职时间。
     */
    private LocalDateTime admitTime;

    /**
     * 职位状态，取值来自数据字典。
     */
    private Integer positionStatus;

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

    /**
     * 新增教师校验分组。
     */
    public interface addTeacher {}

    /**
     * 更新教师校验分组。
     */
    public interface updateInfo {}
}
