package org.sg01.example.fc.fcs.model;

import org.sg01.example.fc.fcs.enums.OutboxMessageStatus;
import tools.jackson.databind.JsonNode;

import java.time.Instant;

public record OutboxMessageModel(
    Long id,
    String aggregateType,
    String aggregateId,
    String eventType,
    String topic,
    String messageKey,
    JsonNode payload,
    JsonNode headers,
    OutboxMessageStatus status,
    int attempts,
    String lastError,
    Instant createdAt,
    Instant updatedAt,
    Instant sentAt
){}
