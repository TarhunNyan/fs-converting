package org.sg01.example.fc.fcs.service;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.model.FileModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ArchiveConverterRegistry {

    private final List<ArchiveService> archiveServiceList;

    public Optional<ArchiveService> resolve(FileModel fileModel) {
        return archiveServiceList
                .stream()
                .filter(s -> s.supports(fileModel.fileType()))
                .findFirst();
    }

}
