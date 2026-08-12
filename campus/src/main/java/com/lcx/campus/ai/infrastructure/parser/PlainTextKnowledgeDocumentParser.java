package com.lcx.campus.ai.infrastructure.parser;

import com.lcx.campus.ai.application.ingestion.IngestionException;
import com.lcx.campus.ai.domain.enums.IngestionErrorType;
import com.lcx.campus.ai.domain.model.ParsedDocument;
import com.lcx.campus.ai.domain.model.ParsedSection;
import com.lcx.campus.ai.port.KnowledgeDocumentParser;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class PlainTextKnowledgeDocumentParser implements KnowledgeDocumentParser {
    @Override
    public boolean supports(String fileName) {
        return fileName.toLowerCase().endsWith(".txt");
    }

    @Override
    public ParsedDocument parse(byte[] content, String fileName) {
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(content)).toString();
        } catch (CharacterCodingException exception) {
            throw new IngestionException(IngestionErrorType.PERMANENT, "INVALID_UTF8",
                    "TXT 文件必须使用 UTF-8 编码", exception);
        }
        String normalized = ParserTextSupport.normalize(text);
        List<ParsedSection> sections = new ArrayList<>();
        int cursor = 0;
        for (String paragraph : normalized.split("\\n\\s*\\n|\\n")) {
            String value = paragraph.trim();
            if (!value.isEmpty()) {
                sections.add(new ParsedSection(value, null, null, cursor, cursor + value.length()));
                cursor += value.length() + 1;
            }
        }
        return new ParsedDocument(sections);
    }
}
