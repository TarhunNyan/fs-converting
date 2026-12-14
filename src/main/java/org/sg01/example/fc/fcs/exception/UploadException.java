package org.sg01.example.fc.fcs.exception;

public class UploadException extends FcsException {

    public UploadException() {
        super();
    }

    public UploadException(String message) {
        super(message);
    }

    public UploadException(Exception e) {
        super(e);
    }

    public UploadException(String message, Exception e) {
        super(message, e);
    }

}