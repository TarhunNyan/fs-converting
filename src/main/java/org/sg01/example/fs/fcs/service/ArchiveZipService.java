package org.sg01.example.fs.fcs.service;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fs.fcs.enums.FileType;
import org.sg01.example.fs.fcs.helper.FileTypeService;
import org.sg01.example.fs.fcs.model.FileModel;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class ArchiveZipService implements ArchiveService {

    private final FileTypeService fileTypeService;

    @Override
    public boolean supports(FileType fileType) {
        return fileType == FileType.ZIP;
    }

    @Override
    public List<FileModel> unpack(FileModel fileModel) {
        return switch (fileModel) {
            case null -> List.of();
            case FileModel.FileInMemoryModel s -> unpackHandler(s);
            case FileModel.FileStreamModel s -> unpackHandler(s);
            default -> throw new RuntimeException("Not realized unpack for model: %s".formatted(fileModel));
        };
    }

    @Override
    public FileModel pack(List<FileModel> fileModelCollection, Path filepath) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            for(FileModel fileModel : fileModelCollection) {
                switch (fileModel) {
                    case null -> {}
                    case FileModel.FileInMemoryModel s -> packHandler(zos, s);
                    default -> throw new RuntimeException("Not realized unpack for model: %s".formatted(fileModel));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return new FileModel.FileInMemoryModel(
                filepath,
                FileType.ZIP,
                baos.toByteArray()
        );
    }

    private List<FileModel> unpackHandler(FileModel.FileStreamModel fileModel) {
        try (ZipInputStream zis = new ZipInputStream(fileModel.inputStream())) {
            return unpackHandlerInner(zis, fileModel.metaPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<FileModel> unpackHandler(FileModel.FileInMemoryModel fileModel) {
        byte[] content = fileModel.content();
        InputStream inputStream = new ByteArrayInputStream(content);
        try (ZipInputStream zis = new ZipInputStream(inputStream)) {
            return unpackHandlerInner(zis, fileModel.metaPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<FileModel> unpackHandlerInner(ZipInputStream zis, Path destPath) throws IOException {
        List<FileModel> result = new ArrayList<>();
        for(ZipEntry entry = zis.getNextEntry(); entry != null; entry = zis.getNextEntry()) {
            Path newPath = destPath.resolve(entry.getName()).normalize();

            // защита от zip slip атаки
            if (!newPath.startsWith(destPath)) {
                throw new IOException("Unsupported path %s".formatted(entry.getName()));
            }

            if (!entry.isDirectory()) {
                byte[] fileBytes = zis.readAllBytes();
                Path fileMetaPath = Path.of(entry.getName());
                FileType fileType = fileTypeService.of(fileMetaPath);

                FileModel.FileInMemoryModel fileInMemoryModel = new FileModel.FileInMemoryModel(
                        fileMetaPath,
                        fileType,
                        fileBytes
                );
                result.add(fileInMemoryModel);
            }
        }
        return result;
    }

    private void packHandler(ZipOutputStream zos, FileModel.FileInMemoryModel fileModel) {
        Path path = fileModel.metaPath();
        byte[] content = fileModel.content();
        // в ZIP пути всегда через прямой слэш
        String entryNameSlashReplaced = path.toString().replace('\\', '/');
        // убираем ведущий слэш если есть
        String entryName = entryNameSlashReplaced.startsWith("/") ? entryNameSlashReplaced.substring(1) : entryNameSlashReplaced;
        ZipEntry entry = new ZipEntry(entryName);
        try {
            zos.putNextEntry(entry);
            zos.write(content);
            zos.closeEntry();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
