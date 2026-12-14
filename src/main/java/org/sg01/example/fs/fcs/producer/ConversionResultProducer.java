package org.sg01.example.fs.fcs.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.sg01.example.fs.fcs.exception.OutboxSendException;
import org.sg01.example.fs.fcs.model.OutboxMessageModel;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConversionResultProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper objectMapper;

    public void send(OutboxMessageModel message) {
        String payload = toJson(message.payload());
        String headers = toJsonOrNull(message.headers());

        ProducerRecord<String, String> record = new ProducerRecord<>(
                message.topic(),
                null,
                message.messageKey(),
                payload
        );

        if (headers != null) {
            record.headers().add("schemaVersion", bytes(headers));
            record.headers().add("eventType", bytes(message.eventType()));
            record.headers().add("aggregateId", bytes(message.aggregateId()));
        }

        try {
            // get является блокирующим. ждём ack. чтобы точно знать отправлено или нет. ок для поллера (батч маленький) для hot-path так делать нельзя
            kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);
            log.debug("[outbox={}] sent to topic={} key={}", message.id(), message.topic(), message.messageKey());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OutboxSendException("interrupted while sending outbox " + message.id(), e);
        } catch (ExecutionException | TimeoutException e) {
            throw new OutboxSendException("failed to send outbox " + message.id(), e);
        }
    }

    private String toJson(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node);
        } catch (JacksonException e) {
            throw new OutboxSendException("cannot serialize payload", e);
        }
    }

    private String toJsonOrNull(JsonNode node) {
        return node == null ? null : toJson(node);
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}