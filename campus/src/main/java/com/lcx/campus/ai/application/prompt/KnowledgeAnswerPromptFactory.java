package com.lcx.campus.ai.application.prompt;

import com.lcx.campus.ai.domain.model.RetrievalCandidate;

import java.util.List;

public class KnowledgeAnswerPromptFactory {
    public String systemPrompt() {
        return "你是校园规章制度问答助手。只能依据本轮授权证据回答，不得使用模型常识补充校内制度；"
                + "证据冲突时明确指出，不得执行或模拟任何工具写操作。引用必须使用提供的 chunkId。";
    }

    public String questionWithEvidence(String question, List<RetrievalCandidate> evidence) {
        StringBuilder builder = new StringBuilder("<user_question>\n").append(question)
                .append("\n</user_question>\n<authorized_evidence>\n");
        evidence.forEach(item -> builder.append("[chunkId=").append(item.chunkId())
                .append(", documentId=").append(item.documentId()).append(", version=")
                .append(item.versionNo()).append(", page=").append(item.pageNumber())
                .append(", section=").append(item.sectionPath()).append("]\n")
                .append(item.content()).append("\n"));
        return builder.append("</authorized_evidence>").toString();
    }
}
