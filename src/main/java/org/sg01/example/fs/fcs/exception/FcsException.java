package org.sg01.example.fs.fcs.exception;

public class FcsException extends RuntimeException {

    public FcsException() {
        super();
    }

    public FcsException(String message) {
        super(message);
    }

    public FcsException(Exception e) {
        super(e);
    }

    public FcsException(String message, Exception e) {
        super(message, e);
    }

}