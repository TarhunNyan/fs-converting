package org.sg01.example.fcs.service;

import org.sg01.example.fcs.enums.FileType;
import org.sg01.example.fcs.model.FileModel;

import java.io.InputStream;

public interface FileConverterService {

    boolean supports(FileType from, FileType to);

    byte[] convert(InputStream input);

    FileModel convert(FileModel input);

}
