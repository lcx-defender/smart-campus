package com.lcx.campus.ai.infrastructure.parser;

import com.lcx.campus.ai.application.ingestion.IngestionException;
import com.lcx.campus.ai.domain.enums.IngestionErrorType;
import com.lcx.campus.ai.domain.model.ParsedDocument;
import com.lcx.campus.ai.domain.model.ParsedSection;
import com.lcx.campus.ai.port.KnowledgeDocumentParser;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PdfKnowledgeDocumentParser implements KnowledgeDocumentParser {
    @Override
    public boolean supports(String fileName) {
        return fileName.toLowerCase().endsWith(".pdf");
    }

    @Override
    public ParsedDocument parse(byte[] content, String fileName) {
        try (PDDocument document = Loader.loadPDF(content)) {
            PDFTextStripper stripper = new PDFTextStripper();
            List<ParsedSection> sections = new ArrayList<>();
            int offset = 0;
            for (int page = 1; page <= document.getNumberOfPages(); page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String text = ParserTextSupport.normalize(stripper.getText(document));
                if (!text.isBlank()) {
                    sections.add(new ParsedSection(text, page, null, offset, offset + text.length()));
                    offset += text.length() + 1;
                }
            }
            if (sections.isEmpty()) {
                throw new IngestionException(IngestionErrorType.OCR_REQUIRED, "OCR_REQUIRED",
                        "PDF 未检测到可提取文本，需要 OCR", null);
            }
            return new ParsedDocument(sections);
        } catch (IOException exception) {
            throw new IngestionException(IngestionErrorType.PERMANENT, "CORRUPT_PDF",
                    "PDF 文件损坏或无法解析", exception);
        }
    }
}
