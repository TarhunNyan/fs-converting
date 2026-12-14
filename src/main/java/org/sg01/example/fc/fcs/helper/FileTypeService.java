package org.sg01.example.fc.fcs.helper;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.enums.FileType;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@RequiredArgsConstructor
public class FileTypeService {

    public FileType of(Path path) {
        return of(path.getFileName().toString());
    }

    public FileType of(String name) {
        return of(name, FileType.UNKNOWN);
    }

    public FileType of(String name, FileType fileType) {
        if (name == null){
            return fileType;
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0) {
            return fileType;
        }
        String ext = name.substring(dot + 1).toUpperCase();
        return switch (ext) {
            case "TXT" -> FileType.TXT;
            case "PNG" -> FileType.PNG;
            case "JPG", "JPEG" -> FileType.JPG;
            case "ZIP" -> FileType.ZIP;
            default -> fileType;
        };
    }

    public String fileTypeToString(FileType fileType) {
        return switch (fileType) {
            case null -> "";
            case UNKNOWN -> "";
            case JPG -> "jpg";
            case PNG -> "png";
            case TXT -> "txt";
            case ZIP -> "zip";
            case PDF -> "pdf";
        };
    }

    public String fileTypeToContentType(FileType fileType) {
        return switch (fileType) {
            case null -> MediaType.APPLICATION_OCTET_STREAM_VALUE;
            case UNKNOWN -> MediaType.APPLICATION_OCTET_STREAM_VALUE;
            case JPG -> MediaType.IMAGE_JPEG_VALUE;
            case PNG -> MediaType.IMAGE_PNG_VALUE;
            case TXT -> MediaType.TEXT_PLAIN_VALUE;
            case ZIP -> "application/zip";
            case PDF -> MediaType.APPLICATION_PDF_VALUE;
        };
    }

    public Path updateFileType(Path path, FileType newFileType) {
        String newFileTypeString = fileTypeToString(newFileType);
        String rawPath = path.toString();
        int dot = rawPath.lastIndexOf('.');
        String base = dot > 0 ? rawPath.substring(0, dot) : rawPath;
        String newRawPath = !newFileTypeString.isEmpty() ? base + "." + newFileTypeString : base;
        return Path.of(newRawPath);
    }

}
