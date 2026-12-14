package org.sg01.example.fc.fcs.service;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.helper.FileModelService;
import org.sg01.example.fc.fcs.helper.FileTypeService;
import org.sg01.example.fc.fcs.helper.PdfDocumentBuilder;
import org.sg01.example.fc.fcs.model.FileModel;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class FileConverterJpgToPdfService implements FileConverterService {

    private final PdfDocumentBuilder pdfDocumentBuilder;
    private final FileModelService fileModelService;
    private final FileTypeService fileTypeService;

    @Override
    public boolean supports(FileType from, FileType to) {
        return from == FileType.JPG && to == FileType.PDF;
    }

    @Override
    public byte[] convert(InputStream input) {
        try {
            PDDocument pdDocument = pdfDocumentBuilder.createPDDocument();

            BufferedImage img = ImageIO.read(input);
            pdfDocumentBuilder.addImage(pdDocument, img);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pdDocument.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FileModel convert(FileModel fileModel) {
        InputStream inputStream = fileModelService.getInputStream(fileModel);
        byte[] converted = convert(inputStream);
        Path metaPath = fileModelService.extractMetaPath(fileModel);
        Path newMetaPath = fileTypeService.updateFileType(metaPath, FileType.PDF);
        return new FileModel.FileInMemoryModel(newMetaPath, FileType.PDF, converted);
    }

}