package com.lcx.campus.ai.infrastructure.parser;

import com.lcx.campus.ai.domain.model.ParsedDocument;
import com.lcx.campus.ai.domain.model.ParsedSection;
import com.lcx.campus.ai.port.KnowledgeDocumentParser;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MarkdownKnowledgeDocumentParser implements KnowledgeDocumentParser {
    @Override
    public boolean supports(String fileName) {
        return fileName.toLowerCase().endsWith(".md");
    }

    @Override
    public ParsedDocument parse(byte[] content, String fileName) {
        String text = ParserTextSupport.normalize(new String(content, StandardCharsets.UTF_8));
        List<String> headings = new ArrayList<>();
        List<ParsedSection> sections = new ArrayList<>();
        StringBuilder body = new StringBuilder();
        int sectionStart = 0;
        int cursor = 0;
        for (String line : text.split("\\n", -1)) {
            int level = headingLevel(line);
            if (level > 0) {
                flush(sections, body, headings, sectionStart);
                String heading = line.substring(level).trim();
                while (headings.size() >= level) {
                    headings.remove(headings.size() - 1);
                }
                headings.add(heading);
                sectionStart = cursor + line.length() + 1;
            } else {
                if (body.length() > 0) {
                    body.append('\n');
                }
                body.append(line);
            }
            cursor += line.length() + 1;
        }
        flush(sections, body, headings, sectionStart);
        return new ParsedDocument(sections);
    }

    private int headingLevel(String line) {
        int level = 0;
        while (level < line.length() && level < 6 && line.charAt(level) == '#') {
            level++;
        }
        return level > 0 && level < line.length() && line.charAt(level) == ' ' ? level : 0;
    }

    private void flush(List<ParsedSection> sections, StringBuilder body, List<String> headings, int start) {
        String value = body.toString().trim();
        if (!value.isEmpty()) {
            sections.add(new ParsedSection(value, null, String.join(" / ", headings),
                    start, start + value.length()));
        }
        body.setLength(0);
    }
}
