package org.sg01.example.fs.fcs.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.sg01.example.fs.fcs.enums.FileType;
import org.sg01.example.fs.fcs.helper.FileModelFactory;
import org.sg01.example.fs.fcs.helper.FileModelService;
import org.sg01.example.fs.fcs.helper.FileTypeService;
import org.sg01.example.fs.fcs.helper.PdfConstant;
import org.sg01.example.fs.fcs.helper.PdfDocumentBuilder;
import org.sg01.example.fs.fcs.model.FileModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        ConverterProcessor.class,
        FileConverterRegistry.class,
        FileConverterJpgToPdfService.class,
        FileConverterPngToPdfService.class,
        PdfDocumentBuilder.class,
        ArchiveZipService.class,
        ArchiveConverterRegistry.class,
        PdfConstant.class,
        FileModelService.class,
        FileTypeService.class,
        FileModelFactory.class
})
class FileConverterZipToZipPdfServiceTest {

    @Autowired
    private ConverterProcessor converterProcessor;

    @Autowired
    private FileModelFactory fileModelFactory;

    @Test
    void convertZipToPDF() throws Exception {
        // WHEN
        String inputPath = "/convert/SomeZip.zip";
        Path outputPath = Path.of("target", "test", "pdf_converted", "some-zip.zip");
        // GIVEN
        FileModel inputFileModel = fileModelFactory.ofResource(inputPath);
        FileModel fileConverted = converterProcessor.convert(inputFileModel, FileType.PDF);
        // THEN
        if (fileConverted instanceof FileModel.FileInMemoryModel s) {
            byte[] content = s.content();
            assertNotNull(content);
            assertTrue(content.length > 0);

            // save result to watch PDF file
            Files.createDirectories(outputPath.getParent());
            Files.write(outputPath, content);
        }
    }

}