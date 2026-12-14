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
        FileConverterPngToPdfService.class
})
class FileConverterPngToPdfServiceTest {

    @Autowired
    private FileConverterPngToPdfService fileConverterPngToPdfService;

    @Test
    void convertPngToPDFFile() throws Exception {
        // WHEN
        String inputPath = "/convert/SomeImagePNG.png";
        Path outputPath = Path.of("target", "test", "pdf_converted", "some-image-png.pdf");
        byte[] pdfConverted;
        // GIVEN
        try (InputStream in = getClass().getResourceAsStream(inputPath)) {
            assertNotNull(in, inputPath + " not fount in test resources");
            pdfConverted = fileConverterPngToPdfService.convert(in);
        }
        // THEN
        assertNotNull(pdfConverted);
        assertTrue(pdfConverted.length > 0);

        // save result to watch PDF file
        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, pdfConverted);
    }

    @Test
    void supportsFromPngToPDF() {
        // WHEN
        // GIVEN
        // THEN
        assertTrue(fileConverterPngToPdfService.supports(FileType.PNG, FileType.PDF));
    }

}