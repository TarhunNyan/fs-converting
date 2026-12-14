package org.sg01.example.fc.fcs.exception;

public class DownloadException extends FcsException {

    public DownloadException() {
        super();
    }

    public DownloadException(String message) {
        super(message);
    }

    public DownloadException(Exception e) {
        super(e);
    }

    public DownloadException(String message, Exception e) {
        super(message, e);
    }

}