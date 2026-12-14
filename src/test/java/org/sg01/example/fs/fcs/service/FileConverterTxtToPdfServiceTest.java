package org.sg01.example.fs.fcs.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.sg01.example.fs.fcs.enums.FileType;
import org.sg01.example.fs.fcs.helper.FileModelService;
import org.sg01.example.fs.fcs.helper.FileTypeService;
import org.sg01.example.fs.fcs.helper.PdfConstant;
import org.sg01.example.fs.fcs.helper.PdfDocumentBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        PdfConstant.class,
        PdfDocumentBuilder.class,
        FileModelService.class,
        FileTypeService.class,
        FileConverterTxtToPdfService.class
})
class FileConverterTxtToPdfServiceTest {

    @Autowired
    private FileConverterTxtToPdfService fileConverterTxtToPdfService;

    @Test
    void convertEnglishTextToPDF() throws Exception {
        // WHEN
        String inputPath = "/convert/SomeTextEN.txt";
        Path outputPath = Path.of("target", "test", "pdf_converted", "some-text-en.pdf");
        byte[] pdfConverted;
        // GIVEN
        try (InputStream in = getClass().getResourceAsStream(inputPath)) {
            assertNotNull(in, inputPath + " not fount in test resources");
            pdfConverted = fileConverterTxtToPdfService.convert(in);
        }
        // THEN
        assertNotNull(pdfConverted);
        assertTrue(pdfConverted.length > 0);

        // save result to watch PDF file
        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, pdfConverted);
    }

    @Test
    void convertRussianTextToPDF() throws Exception {
        // WHEN
        String inputPath = "/convert/SomeTextRU.txt";
        Path outputPath = Path.of("target", "test", "pdf_converted", "some-text-ru.pdf");
        byte[] pdfConverted;
        // GIVEN
        try (InputStream in = getClass().getResourceAsStream(inputPath)) {
            assertNotNull(in, inputPath + " not fount in test resources");
            pdfConverted = fileConverterTxtToPdfService.convert(in);
        }
        // THEN
        assertNotNull(pdfConverted);
        assertTrue(pdfConverted.length > 0);

        // save result to watch PDF file
        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, pdfConverted);
    }

    @Test
    void convertEmptyInput() throws Exception {
        // WHEN
        Path outputPath = Path.of("target", "test", "pdf_converted", "some-text-ru.pdf");
        // GIVEN
        byte[] pdfConverted = fileConverterTxtToPdfService.convert(new ByteArrayInputStream(new byte[0]));
        // THEN
        assertNotNull(pdfConverted);
        assertTrue(pdfConverted.length > 0);

        // save result to watch PDF file
        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, pdfConverted);
    }

    @Test
    void supportsFromTxtToPDF() {
        // WHEN
        // GIVEN
        // THEN
        assertTrue(fileConverterTxtToPdfService.supports(FileType.TXT, FileType.PDF));
    }

}