package org.sg01.example.fc.fcs.helper;

import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.model.FileModel;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@Component
public class FileModelService {

    public long getContentLength(FileModel fileModel) {
        return switch (fileModel) {
            case FileModel.FileInMemoryModel s -> s.content().length;
            case FileModel.FileStreamModel s -> s.contentSize();
            case FileModel.FileLocalModel s -> s.contentSize();
        };
    }

    public InputStream getInputStream(FileModel fileModel) {
        try (InputStream in = new ByteArrayInputStream(getContent(fileModel))) {
            return in;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] getContent(FileModel fileModel) {
        return switch (fileModel) {
            case FileModel.FileInMemoryModel s -> s.content();
            default -> new byte[0];
        };
    }

    public Path extractMetaPath(FileModel fileModel) {
        return switch (fileModel) {
            case FileModel.FileInMemoryModel s -> s.metaPath();
            case FileModel.FileStreamModel s -> s.metaPath();
            case FileModel.FileLocalModel s -> s.metaPath();
        };
    }

    public FileType extractFileType(FileModel fileModel) {
        return switch (fileModel) {
            case FileModel.FileInMemoryModel s -> s.fileType();
            case FileModel.FileStreamModel s -> s.fileType();
            case FileModel.FileLocalModel s -> s.fileType();
        };
    }

}
