package com.lcx.campus.ai.api.dto.document;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.lcx.campus.ai.api.json.StrictIntegerDeserializer;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KnowledgeDocumentStatusRequest {
    @NotNull
    @JsonDeserialize(using = StrictIntegerDeserializer.class)
    private Integer status;
}
