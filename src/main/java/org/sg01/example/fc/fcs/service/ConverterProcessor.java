package org.sg01.example.fc.fcs.service;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.helper.FileModelService;
import org.sg01.example.fc.fcs.model.FileModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConverterProcessor {

    private final FileConverterRegistry fileConverterRegistry;
    private final ArchiveConverterRegistry archiveConverterRegistry;
    private final FileModelService fileModelService;

    public FileModel convert(FileModel fileModel, FileType target) {
        Optional<ArchiveService> archiveServiceOpt = archiveConverterRegistry.resolve(fileModel);

        List<FileModel> fileModelList = archiveServiceOpt
                .map(s -> s.unpack(fileModel))
                .orElseGet(() -> List.of(fileModel));

        List<FileModel> convertedFiles = new ArrayList<>(fileModelList.size());
        for(FileModel fm : fileModelList) {
            FileConverterService fileConverterService = fileConverterRegistry.resolve(fm, target);
            FileModel convertedFileModel = fileConverterService.convert(fm);
            convertedFiles.add(convertedFileModel);
        }
        return archiveServiceOpt
                .map(s -> s.pack(convertedFiles, fileModelService.extractMetaPath(fileModel)))
                .orElseGet(convertedFiles::getFirst);
    }

}
