package org.sg01.example.fc.fcs.model;

public record InboxEnvelope<T>(String topic, int partition, long offset, T value) {
}
