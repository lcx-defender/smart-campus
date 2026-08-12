package com.lcx.campus.ai.infrastructure.parser;

import com.lcx.campus.ai.application.ingestion.IngestionException;
import com.lcx.campus.ai.domain.model.ParsedDocument;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeDocumentParserTest {
    @Test
    void pdfPreservesPageNumberAndDetectsScannedDocument() throws Exception {
        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                stream.newLineAtOffset(50, 700);
                stream.showText("Campus rule one");
                stream.endText();
            }
            document.save(output);
            pdf = output.toByteArray();
        }
        ParsedDocument parsed = new PdfKnowledgeDocumentParser().parse(pdf, "rules.pdf");
        assertEquals(1, parsed.sections().get(0).pageNumber());

        try (PDDocument empty = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            empty.addPage(new PDPage());
            empty.save(output);
            assertThrows(IngestionException.class,
                    () -> new PdfKnowledgeDocumentParser().parse(output.toByteArray(), "scan.pdf"));
        }
    }

    @Test
    void docxAndMarkdownPreserveHeadingPathAndTxtOffsets() throws Exception {
        byte[] docx;
        try (XWPFDocument document = new XWPFDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.createParagraph().setStyle("Heading1");
            document.getParagraphs().get(0).createRun().setText("第一章");
            document.createParagraph().createRun().setText("正文内容");
            document.write(output);
            docx = output.toByteArray();
        }
        assertEquals("第一章", new DocxKnowledgeDocumentParser().parse(docx, "rules.docx")
                .sections().get(0).sectionPath());
        assertEquals("第一章 / 第一条", new MarkdownKnowledgeDocumentParser().parse(
                "# 第一章\n## 第一条\n内容".getBytes(StandardCharsets.UTF_8), "rules.md")
                .sections().get(0).sectionPath());
        assertTrue(new PlainTextKnowledgeDocumentParser().parse(
                "第一行\n第二行".getBytes(StandardCharsets.UTF_8), "rules.txt")
                .sections().get(0).endOffset() > 0);
    }
}
