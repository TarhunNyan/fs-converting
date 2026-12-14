
package org.sg01.example.fs.fcs.service;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fs.fcs.enums.FileType;
import org.sg01.example.fs.fcs.exception.UnsupportedFileTypeException;
import org.sg01.example.fs.fcs.model.FileModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FileConverterRegistry {

    private final List<FileConverterService> fileConverterList;

    public FileConverterService resolve(FileModel fileModel, FileType targetType) {
        return fileConverterList
                .stream()
                .filter(s -> s.supports(fileModel.fileType(), targetType))
                .findFirst()
                .orElseThrow(() -> new UnsupportedFileTypeException(fileModel, targetType));
    }

}