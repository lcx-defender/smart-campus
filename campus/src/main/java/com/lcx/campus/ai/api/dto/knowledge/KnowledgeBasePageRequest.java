package com.lcx.campus.ai.api.dto.knowledge;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.lcx.campus.ai.api.json.StrictIntegerDeserializer;
import lombok.Data;

@Data
public class KnowledgeBasePageRequest {
    private String name;

    @JsonDeserialize(using = StrictIntegerDeserializer.class)
    private Integer status;

    private Integer pageNo;
    private Integer pageSize;
}
