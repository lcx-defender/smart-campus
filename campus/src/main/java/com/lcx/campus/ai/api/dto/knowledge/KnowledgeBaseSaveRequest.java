package com.lcx.campus.ai.api.dto.knowledge;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.lcx.campus.ai.api.json.StrictIntegerDeserializer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class KnowledgeBaseSaveRequest {
    @NotBlank(message = "知识库名称不能为空")
    @Size(max = 100, message = "知识库名称不能超过100个字符")
    private String name;

    @Size(max = 500, message = "知识库说明不能超过500个字符")
    private String description = "";

    @NotNull(message = "全校可见标识不能为空")
    @JsonDeserialize(using = StrictIntegerDeserializer.class)
    private Integer isSchoolWide;

    private List<Long> roleIds = List.of();
    private List<Long> departmentIds = List.of();
}
