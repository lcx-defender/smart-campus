package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 字典类型保存参数。
 */
@Data
public class DictTypeSaveDto {

    private Long dictId;

    @NotBlank(message = "字典名称不能为空")
    @Size(max = 100, message = "字典名称不能超过100个字符")
    private String dictName;

    @NotBlank(message = "字典类型不能为空")
    @Size(max = 100, message = "字典类型不能超过100个字符")
    @Pattern(regexp = "^[a-z][a-z0-9_]*$", message = "字典类型只能包含小写字母、数字和下划线")
    private String dictType;

    @NotNull(message = "字典状态不能为空")
    @Min(value = 0, message = "字典状态不合法")
    @Max(value = 1, message = "字典状态不合法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
