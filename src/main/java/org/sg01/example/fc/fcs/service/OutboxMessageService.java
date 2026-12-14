package org.sg01.example.fc.fcs.service;

import lombok.extern.slf4j.Slf4j;
import org.sg01.example.fc.fcs.entity.OutboxMessage;
import org.sg01.example.fc.fcs.enums.AggregateType;
import org.sg01.example.fc.fcs.enums.EventType;
import org.sg01.example.fc.fcs.enums.OutboxMessageStatus;
import org.sg01.example.fc.fcs.enums.TaskStatus;
import org.sg01.example.fc.fcs.helper.StringService;
import org.sg01.example.fc.fcs.mapper.OutboxMessageMapper;
import org.sg01.example.fc.fcs.model.ConversionTaskModel;
import org.sg01.example.fc.fcs.model.OutboxMessageModel;
import org.sg01.example.fc.fcs.repository.OutboxMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OutboxMessageService {

    private final OutboxMessageRepository outboxMessageRepository;
    private final StringService stringService;
    private final JsonMapper jsonMapper;
    private final OutboxMessageMapper outboxMessageMapper;
    private final String TOPIC_CONVERSION_DONE;
    private final int MAX_ATTEMPTS;

    public OutboxMessageService(
            OutboxMessageRepository outboxMessageRepository,
            StringService stringService,
            JsonMapper jsonMapper,
            OutboxMessageMapper outboxMessageMapper,
            @Value("${app.kafka.topics.output:file.convert.result}") String TOPIC_CONVERSION_DONE,
            @Value("${app.outbox.job-max-attempts:10}") int MAX_ATTEMPTS
    ) {
        this.outboxMessageRepository = outboxMessageRepository;
        this.stringService = stringService;
        this.jsonMapper = jsonMapper;
        this.outboxMessageMapper = outboxMessageMapper;
        this.TOPIC_CONVERSION_DONE = TOPIC_CONVERSION_DONE;
        this.MAX_ATTEMPTS = MAX_ATTEMPTS;
    }

    public void enqueueConversionDone(ConversionTaskModel task) {
        OutboxMessage message = new OutboxMessage();
        message.setAggregateType(AggregateType.CONVERSION_TASK);
        message.setAggregateId(String.valueOf(task.id()));
        message.setEventType(EventType.CONVERSION_DONE.getValue());
        message.setTopic(TOPIC_CONVERSION_DONE);
        message.setMessageKey(String.valueOf(task.id()));
        message.setPayload(buildPayload(task));
        message.setHeaders(buildHeaders());
        message.setStatus(OutboxMessageStatus.NEW);

        outboxMessageRepository.save(message);
        log.debug("[task={}] enqueued outbox event", task.id());
    }

    @Transactional
    public Set<OutboxMessageModel> takeAndLockTasks(int batch) {
        List<OutboxMessage> outboxMessageList = outboxMessageRepository.findByStatus(
                OutboxMessageStatus.NEW,
                PageRequest.of(0, batch)
        );
        outboxMessageList.forEach(task -> task.setStatus(OutboxMessageStatus.IN_PROCESS));
        outboxMessageRepository.saveAll(outboxMessageList);

        return outboxMessageList
                .stream()
                .map(outboxMessageMapper::toModel)
                .collect(Collectors.toSet());
    }

    @Transactional
    public void markSent(long id) {
        OutboxMessage message = outboxMessageRepository.getReferenceById(id);
        message.setStatus(OutboxMessageStatus.SENT);
        message.setLastError(null);
        outboxMessageRepository.save(message);
    }

    @Transactional
    public void markFailed(long id, Throwable e) {
        OutboxMessage message = outboxMessageRepository.getReferenceById(id);
        message.setAttempts(message.getAttempts() + 1);
        message.setLastError(stringService.truncate(e.getMessage(), 1000));
        if (message.getAttempts() >= MAX_ATTEMPTS) {
            message.setStatus(OutboxMessageStatus.FAILED);
        } else {
            message.setStatus(OutboxMessageStatus.NEW);
        }
        outboxMessageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public Set<OutboxMessageModel> findStale(OutboxMessageStatus status, Instant threshold, Pageable pageable) {
        return outboxMessageRepository
                .findByStatusAndUpdatedAtBefore(status, threshold, pageable)
                .stream()
                .map(outboxMessageMapper::toModel)
                .collect(Collectors.toSet());
    }

    @Transactional
    public int restartStale(OutboxMessageModel message, String reason) {
        // при превышении числа попыток, тут ничего не делаем
        // потому что надо отправить в DLQ, а тут это делать низя (
        return outboxMessageRepository.restartStale(message.id(), OutboxMessageStatus.IN_PROCESS, OutboxMessageStatus.NEW, reason);
    }

    private JsonNode buildPayload(ConversionTaskModel task) {
        ObjectNode node = jsonMapper.createObjectNode();
        node.put("taskId", task.id());
        node.put("status", TaskStatus.DONE.name());
        node.put("fileId", task.sourcePath());
        node.put("finishedAt", Instant.now().toString());
        return node;
    }

    private JsonNode buildHeaders() {
        ObjectNode headers = jsonMapper.createObjectNode();
        headers.put("contentType", "application/json");
        headers.put("schemaVersion", "1");
        return headers;
    }

}