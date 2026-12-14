package org.sg01.example.fc.fcs.exception;

import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.model.FileModel;

public class UnsupportedFileTypeException extends FcsException {

    public UnsupportedFileTypeException(String message) {
        super(message);
    }

    public UnsupportedFileTypeException(FileModel from, FileType to) {
        super("from: %s, to: %s".formatted(from, to));
    }

    public UnsupportedFileTypeException(String message, Exception e) {
        super(message, e);
    }

}
