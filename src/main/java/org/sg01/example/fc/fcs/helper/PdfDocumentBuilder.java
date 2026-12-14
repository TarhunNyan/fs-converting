package org.sg01.example.fc.fcs.helper;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PdfDocumentBuilder {

    private final PdfConstant pdfConstant;

    public PDDocument createPDDocument() {
        return new PDDocument();
    }

    public void addText(PDDocument doc, String text) throws IOException {
        InputStream defaultFont = new ByteArrayInputStream(pdfConstant.getDefaultFont());
        float fontSize = pdfConstant.getDefaultFontSize();
        float margin = pdfConstant.getDefaultMargin();
        float leading = pdfConstant.getDefaultLeading();

        PDPage page = new PDPage(PDRectangle.A4);
        doc.addPage(page);

        PDType0Font font = PDType0Font.load(doc, defaultFont, true);
        PDPageContentStream cs = new PDPageContentStream(doc, page);
        cs.setFont(font, fontSize);
        cs.beginText();
        cs.newLineAtOffset(margin, PDRectangle.A4.getHeight() - margin);

        float usableWidth = PDRectangle.A4.getWidth() - 2 * margin;
        int lineCount = 0;
        for (String rawLine : text.split("\n", -1)) {
            for (String line : wrap(rawLine, font, fontSize, usableWidth)) {
                if (lineCount > 0 && pageBottomReached(doc, cs, lineCount)) {
                    cs.endText();
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    cs.setFont(font, fontSize);
                    cs.beginText();
                    cs.newLineAtOffset(margin, PDRectangle.A4.getHeight() - margin);
                    lineCount = 0;
                }
                cs.showText(line.replace("\t", "    "));
                cs.newLineAtOffset(0, -leading);
                lineCount++;
            }
        }
        cs.endText();
        cs.close();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.save(out);
    }

    public void addImage(PDDocument doc, BufferedImage img) throws IOException {
        PDPage page = new PDPage(new PDRectangle(img.getWidth(), img.getHeight()));
        doc.addPage(page);

        PDImageXObject pdImage = LosslessFactory.createFromImage(doc, img);

        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            cs.drawImage(pdImage, 0, 0);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.save(out);
    }
//
//    public byte[] convert(InputStream input) throws Exception {
//        String text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
//
//        try (PDDocument doc = new PDDocument()) {
//            InputStream defaultFont = new ByteArrayInputStream(pdfConstant.getDefaultFont());
//            float fontSize = pdfConstant.getDefaultFontSize();
//            float margin = pdfConstant.getDefaultMargin();
//            float leading = pdfConstant.getDefaultLeading();
//
//            PDPage page = new PDPage(PDRectangle.A4);
//            doc.addPage(page);
//
//            PDType0Font font = PDType0Font.load(doc, defaultFont, true);
//            PDPageContentStream cs = new PDPageContentStream(doc, page);
//            cs.setFont(font, fontSize);
//            cs.beginText();
//            cs.newLineAtOffset(margin, PDRectangle.A4.getHeight() - margin);
//
//            float usableWidth = PDRectangle.A4.getWidth() - 2 * margin;
//            int lineCount = 0;
//            for (String rawLine : text.split("\n", -1)) {
//                for (String line : wrap(rawLine, font, fontSize, usableWidth)) {
//                    if (lineCount > 0 && pageBottomReached(doc, cs, lineCount)) {
//                        cs.endText();
//                        cs.close();
//                        page = new PDPage(PDRectangle.A4);
//                        doc.addPage(page);
//                        cs = new PDPageContentStream(doc, page);
//                        cs.setFont(font, fontSize);
//                        cs.beginText();
//                        cs.newLineAtOffset(margin, PDRectangle.A4.getHeight() - margin);
//                        lineCount = 0;
//                    }
//                    cs.showText(line.replace("\t", "    "));
//                    cs.newLineAtOffset(0, -leading);
//                    lineCount++;
//                }
//            }
//            cs.endText();
//            cs.close();
//
//            ByteArrayOutputStream out = new ByteArrayOutputStream();
//            doc.save(out);
//            return out.toByteArray();
//        }
//    }

    private boolean pageBottomReached(PDDocument doc, PDPageContentStream cs, int lines) {
        float margin = pdfConstant.getDefaultMargin();
        float leading = pdfConstant.getDefaultLeading();

        return lines * leading > PDRectangle.A4.getHeight() - 2 * margin;
    }

    private List<String> wrap(String line, PDFont font, float size, float maxWidth) throws IOException {
        List<String> result = new ArrayList<>();
        if (line.isEmpty()) { result.add(""); return result; }
        StringBuilder current = new StringBuilder();
        for (char ch : line.toCharArray()) {
            String candidate = current.toString() + ch;
            if (font.getStringWidth(candidate) / 1000 * size > maxWidth) {
                result.add(current.toString());
                current.setLength(0);
            }
            current.append(ch);
        }
        if (current.length() > 0) {
            result.add(current.toString());
        }
        return result;
    }

}
