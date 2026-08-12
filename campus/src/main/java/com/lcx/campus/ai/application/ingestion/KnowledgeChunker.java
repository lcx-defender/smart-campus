package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.model.KnowledgeChunk;
import com.lcx.campus.ai.domain.model.ParsedDocument;
import com.lcx.campus.ai.domain.model.ParsedSection;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

public class KnowledgeChunker {
    private final int maxCharacters;
    private final int overlapCharacters;

    public KnowledgeChunker(int maxCharacters, int overlapCharacters) {
        if (maxCharacters < 100 || overlapCharacters < 0 || overlapCharacters >= maxCharacters) {
            throw new IllegalArgumentException("切块参数无效");
        }
        this.maxCharacters = maxCharacters;
        this.overlapCharacters = overlapCharacters;
    }

    public List<KnowledgeChunk> chunk(Long tenantId, Long documentId, Integer versionNo,
                                     ParsedDocument document) {
        List<KnowledgeChunk> result = new ArrayList<>();
        int ordinal = 0;
        for (ParsedSection section : document.sections()) {
            String content = normalize(section.content());
            int localStart = 0;
            while (localStart < content.length()) {
                int localEnd = Math.min(content.length(), localStart + maxCharacters);
                String chunkText = content.substring(localStart, localEnd).trim();
                if (!chunkText.isEmpty()) {
                    int start = safeOffset(section.startOffset()) + localStart;
                    int end = safeOffset(section.startOffset()) + localEnd;
                    result.add(new KnowledgeChunk(chunkId(tenantId, documentId, versionNo, ordinal, chunkText),
                            ordinal, chunkText, section.pageNumber(), section.sectionPath(), start, end));
                    ordinal++;
                }
                if (localEnd == content.length()) {
                    break;
                }
                localStart = localEnd - overlapCharacters;
            }
        }
        return List.copyOf(result);
    }

    private String normalize(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n')
                .replaceAll("[\\t ]+", " ").trim();
    }

    private int safeOffset(Integer offset) {
        return offset == null ? 0 : offset;
    }

    private String chunkId(Long tenantId, Long documentId, Integer versionNo, int ordinal, String text) {
        String value = tenantId + ":" + documentId + ":" + versionNo + ":" + ordinal + ":" + text;
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("JVM 不支持 SHA-256", exception);
        }
    }
}
