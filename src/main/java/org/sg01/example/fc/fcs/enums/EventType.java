package org.sg01.example.fc.fcs.enums;

public enum EventType {

    CONVERSION_DONE("conversion.done");

    private final String value;

    EventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
