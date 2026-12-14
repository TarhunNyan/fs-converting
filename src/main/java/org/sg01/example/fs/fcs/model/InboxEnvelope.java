package org.sg01.example.fs.fcs.model;

public record InboxEnvelope<T>(String topic, int partition, long offset, T value) {
}
