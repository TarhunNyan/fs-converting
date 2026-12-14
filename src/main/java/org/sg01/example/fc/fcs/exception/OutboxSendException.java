package org.sg01.example.fc.fcs.exception;

public class OutboxSendException extends FcsException {

    public OutboxSendException() {
        super();
    }

    public OutboxSendException(String message) {
        super(message);
    }

    public OutboxSendException(Exception e) {
        super(e);
    }

    public OutboxSendException(String message, Exception e) {
        super(message, e);
    }

}
