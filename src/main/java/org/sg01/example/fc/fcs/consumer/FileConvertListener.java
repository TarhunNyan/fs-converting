package org.sg01.example.fc.fcs.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.sg01.example.fc.fcs.dto.ConversionEventDTO;
import org.sg01.example.fc.fcs.model.ConversionTaskModel;
import org.sg01.example.fc.fcs.model.InboxEnvelope;
import org.sg01.example.fc.fcs.service.ConversionEventProcessor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class FileConvertListener {

    private final ConversionEventProcessor conversionEventProcessor;

    @KafkaListener(topics = "${app.kafka.topics.input}", groupId = "${app.kafka.topics.group-id}")
    public void onMessage(ConsumerRecord<String, ConversionEventDTO> record, Acknowledgment ack) {
        InboxEnvelope<ConversionEventDTO> inboxEnvelope = new InboxEnvelope<>(
                record.topic(),
                record.partition(),
                record.offset(),
                record.value()
        );
        try {
            Optional<ConversionTaskModel> taskOpt = conversionEventProcessor.tryStart(inboxEnvelope);
            if (taskOpt.isEmpty()) {
                log.info("Duplicate message {}, skip", record.value().getMessageId());
            }
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process message {}", record.value().getMessageId(), e);
            throw e;
        }
    }

}