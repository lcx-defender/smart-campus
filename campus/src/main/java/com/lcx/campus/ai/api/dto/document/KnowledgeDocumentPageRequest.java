package com.lcx.campus.ai.api.dto.document;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.lcx.campus.ai.api.json.StrictIntegerDeserializer;
import lombok.Data;

@Data
public class KnowledgeDocumentPageRequest {
    private String name;
    @JsonDeserialize(using = StrictIntegerDeserializer.class)
    private Integer status;
    private Integer pageNo;
    private Integer pageSize;
}
