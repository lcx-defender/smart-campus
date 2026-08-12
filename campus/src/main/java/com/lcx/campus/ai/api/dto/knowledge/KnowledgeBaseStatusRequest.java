package com.lcx.campus.ai.api.dto.knowledge;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.lcx.campus.ai.api.json.StrictIntegerDeserializer;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KnowledgeBaseStatusRequest {
    @NotNull(message = "知识库状态不能为空")
    @JsonDeserialize(using = StrictIntegerDeserializer.class)
    private Integer status;
}
