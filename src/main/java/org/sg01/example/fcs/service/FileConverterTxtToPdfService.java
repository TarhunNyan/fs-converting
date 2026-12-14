package org.sg01.example.fcs.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.sg01.example.fcs.enums.FileType;
import org.sg01.example.fcs.helper.FileModelService;
import org.sg01.example.fcs.helper.FileTypeService;
import org.sg01.example.fcs.helper.PdfDocumentBuilder;
import org.sg01.example.fcs.model.FileModel;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class FileConverterTxtToPdfService implements FileConverterService {

    private final PdfDocumentBuilder pdfDocumentBuilder;
    private final FileModelService fileModelService;
    private final FileTypeService fileTypeService;

    @Override
    public boolean supports(FileType from, FileType to) {
        return from == FileType.TXT && to == FileType.PDF;
    }

    @Override
    public byte[] convert(InputStream input) {
        try {
            PDDocument pdDocument = pdfDocumentBuilder.createPDDocument();

            String text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            pdfDocumentBuilder.addText(pdDocument, text);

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
