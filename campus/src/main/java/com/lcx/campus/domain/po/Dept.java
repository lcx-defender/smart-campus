package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 院校部门信息。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_dept")
public class Dept implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 部门ID。
     */
    @TableId(value = "dept_id", type = IdType.AUTO)
    @NotNull(message = "部门ID不能为空", groups = {Dept.update.class})
    private Long deptId;

    /**
     * 父部门ID。
     */
    @NotNull(message = "父部门不能为空", groups = {Dept.insert.class})
    private Long parentId;

    /**
     * 层级，1学校、2学院、3系、4专业、5班级。
     */
    private Integer level;

    /**
     * 子部门列表，不映射数据库字段。
     */
    @TableField(exist = false)
    private List<Dept> children = new ArrayList<>();

    /**
     * 部门名称。
     */
    @NotNull(message = "部门名称不能为空", groups = {Dept.insert.class})
    @ToolParam(description = "部门名称")
    private String deptName;

    /**
     * 负责人。
     */
    private String leader;

    /**
     * 联系电话。
     */
    private String phone;

    /**
     * 邮箱。
     */
    private String email;

    /**
     * 部门状态。
     */
    private Integer status;

    /**
     * 逻辑删除标识。
     */
    private String delFlag;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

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
     * 新增部门校验分组。
     */
    public interface insert {}

    /**
     * 更新部门校验分组。
     */
    public interface update {}
}
