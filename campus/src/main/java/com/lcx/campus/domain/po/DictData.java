package com.lcx.campus.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 字典数据实体，对应具体字典项配置。
 *
 * @author 刘传星
 * @since 2025-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_dict_data")
public class DictData implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 字典编码。
     */
    @TableId(value = "dict_code", type = IdType.AUTO)
    private Long dictCode;

    /**
     * 字典排序。
     */
    @NotNull(message = "字典排序不能为空")
    @Min(value = 0, message = "字典排序不能小于0")
    @Max(value = 65535, message = "字典排序不能大于65535")
    private Integer dictSort;

    /**
     * 字典标签。
     */
    @NotNull(message = "字典标签不能为空")
    private String dictLabel;

    /**
     * 字典键值。
     */
    @NotNull(message = "字典键值不能为空")
    @Min(value = 0, message = "字典键值不能小于0")
    @Max(value = 255, message = "字典键值不能大于255")
    private Integer dictValue;

    /**
     * 字典类型。
     */
    @NotNull(message = "字典类型不能为空")
    private String dictType;

    /**
     * 样式属性，供前端扩展展示使用。
     */
    private String cssClass;

    /**
     * 表格回显样式。
     */
    private String listClass;

    /**
     * 是否默认，1 表示是，0 表示否。
     */
    private Integer isDefault;

    /**
     * 字典状态，1 表示正常，0 表示停用。
     */
    private Integer dictStatus;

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
}
