package org.sg01.example.fc.fcs.service;

import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.model.FileModel;

import java.nio.file.Path;
import java.util.List;

public interface ArchiveService {

    public boolean supports(FileType type);

    public List<FileModel> unpack(FileModel fileModel);

    public FileModel pack(List<FileModel> fileModelCollection, Path filepath);

}
