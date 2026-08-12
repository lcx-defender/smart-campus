package com.lcx.campus.ai.api.dto.document;

import com.lcx.campus.ai.domain.model.KnowledgeDocumentVersionDetails;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class KnowledgeDocumentVersionView {
    private Long documentVersionId;
    private Integer versionNo;
    private Integer status;
    private Integer stage;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private Integer chunkCount;
    private String errorCode;
    private String errorMessage;

    public static KnowledgeDocumentVersionView from(KnowledgeDocumentVersionDetails value) {
        return new KnowledgeDocumentVersionView(value.documentVersionId(), value.versionNo(), value.status(),
                value.stage(), value.originalFileName(), value.contentType(), value.fileSize(), value.chunkCount(),
                value.errorCode(), value.errorMessage());
    }
}
