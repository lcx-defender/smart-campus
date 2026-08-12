package com.lcx.campus.ai.api.dto.document;

import com.lcx.campus.ai.domain.model.KnowledgeDocumentUploadResult;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class KnowledgeDocumentView {
    private Long documentId;
    private Long documentVersionId;
    private Integer versionNo;
    private Integer status;
    private Integer stage;
    private Integer jobStatus;

    public static KnowledgeDocumentView from(KnowledgeDocumentUploadResult result) {
        return new KnowledgeDocumentView(result.documentId(), result.documentVersionId(), result.versionNo(),
                result.status(), result.stage(), result.jobStatus());
    }
}
