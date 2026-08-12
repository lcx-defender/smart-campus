package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 字典数据保存参数。
 */
@Data
public class DictDataSaveDto {

    private Long dictCode;

    @NotNull(message = "字典排序不能为空")
    @Min(value = 0, message = "字典排序不能小于0")
    @Max(value = 65535, message = "字典排序不能大于65535")
    private Integer dictSort;

    @NotBlank(message = "字典标签不能为空")
    @Size(max = 100, message = "字典标签不能超过100个字符")
    private String dictLabel;

    @NotNull(message = "字典键值不能为空")
    @Min(value = 0, message = "字典键值不能小于0")
    @Max(value = 255, message = "字典键值不能大于255")
    private Integer dictValue;

    @NotBlank(message = "字典类型不能为空")
    @Size(max = 100, message = "字典类型不能超过100个字符")
    @Pattern(regexp = "^[a-z][a-z0-9_]*$", message = "字典类型不合法")
    private String dictType;

    @Pattern(regexp = "^(|primary|success|info|warning|danger)$", message = "回显样式不合法")
    private String listClass;

    @NotNull(message = "默认标记不能为空")
    @Min(value = 0, message = "默认标记不合法")
    @Max(value = 1, message = "默认标记不合法")
    private Integer isDefault;

    @NotNull(message = "字典状态不能为空")
    @Min(value = 0, message = "字典状态不合法")
    @Max(value = 1, message = "字典状态不合法")
    private Integer dictStatus;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
