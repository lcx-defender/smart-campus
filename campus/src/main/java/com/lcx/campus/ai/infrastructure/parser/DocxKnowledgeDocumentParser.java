package com.lcx.campus.ai.infrastructure.parser;

import com.lcx.campus.ai.application.ingestion.IngestionException;
import com.lcx.campus.ai.domain.enums.IngestionErrorType;
import com.lcx.campus.ai.domain.model.ParsedDocument;
import com.lcx.campus.ai.domain.model.ParsedSection;
import com.lcx.campus.ai.port.KnowledgeDocumentParser;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DocxKnowledgeDocumentParser implements KnowledgeDocumentParser {
    @Override
    public boolean supports(String fileName) {
        return fileName.toLowerCase().endsWith(".docx");
    }

    @Override
    public ParsedDocument parse(byte[] content, String fileName) {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(content))) {
            List<String> headings = new ArrayList<>();
            List<ParsedSection> sections = new ArrayList<>();
            int cursor = 0;
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = ParserTextSupport.normalize(paragraph.getText());
                if (text.isBlank()) {
                    continue;
                }
                Integer headingLevel = headingLevel(paragraph.getStyle());
                if (headingLevel != null) {
                    while (headings.size() >= headingLevel) {
                        headings.remove(headings.size() - 1);
                    }
                    headings.add(text);
                } else {
                    sections.add(new ParsedSection(text, null, String.join(" / ", headings),
                            cursor, cursor + text.length()));
                }
                cursor += text.length() + 1;
            }
            return new ParsedDocument(sections);
        } catch (IOException | RuntimeException exception) {
            throw new IngestionException(IngestionErrorType.PERMANENT, "CORRUPT_DOCX",
                    "DOCX 文件损坏或无法解析", exception);
        }
    }

    private Integer headingLevel(String style) {
        if (style == null) {
            return null;
        }
        String normalized = style.toLowerCase().replace(" ", "");
        if (!normalized.startsWith("heading")) {
            return null;
        }
        try {
            return Integer.parseInt(normalized.substring("heading".length()));
        } catch (NumberFormatException exception) {
            return 1;
        }
    }
}
