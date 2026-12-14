package org.sg01.example.fs.fcs.service;

import org.sg01.example.fs.fcs.enums.FileType;
import org.sg01.example.fs.fcs.model.FileModel;

import java.io.InputStream;

public interface FileConverterService {

    boolean supports(FileType from, FileType to);

    byte[] convert(InputStream input);

    FileModel convert(FileModel input);

}
