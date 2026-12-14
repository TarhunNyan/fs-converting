package org.sg01.example.fc.fcs.job;

import lombok.extern.slf4j.Slf4j;
import org.sg01.example.fc.fcs.exception.OutboxSendException;
import org.sg01.example.fc.fcs.model.OutboxMessageModel;
import org.sg01.example.fc.fcs.producer.ConversionResultProducer;
import org.sg01.example.fc.fcs.service.OutboxMessageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
public class OutboxPollerJob {

    private final String JOB_NAME = "OutboxPollerJob";

    private final OutboxMessageService outboxMessageService;
    private final ConversionResultProducer conversionResultProducer;
    private final int BATCH_SIZE;
    private final boolean isJobEnabled;

    public OutboxPollerJob(
            OutboxMessageService outboxMessageService,
            ConversionResultProducer conversionResultProducer,
            @Value("${app.outbox.job-max-batch:100}") int BATCH_SIZE,
            @Value("${app.outbox.job-enabled:true}") boolean isJobEnabled
    ) {
        this.outboxMessageService = outboxMessageService;
        this.conversionResultProducer = conversionResultProducer;
        this.BATCH_SIZE = BATCH_SIZE;
        this.isJobEnabled = isJobEnabled;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poller-delay-ms:1000}")
    public void handler() {
        if (isJobEnabled) {
            handlerInner();
        }
    }

    public void handlerInner() {
        log.info("[job={}] Started", JOB_NAME);
        Set<OutboxMessageModel> messageModelSet = outboxMessageService.takeAndLockTasks(BATCH_SIZE);
        log.debug("[job={}] Outbox poller picked messages(count={})", JOB_NAME, messageModelSet.size());

        int send = 0;
        int failed = 0;
        int scanned = 0;

        for (OutboxMessageModel messageModel : messageModelSet) {
            try {
                conversionResultProducer.send(messageModel);
                outboxMessageService.markSent(messageModel.id());
                send += 1;
            } catch (OutboxSendException e) {
                outboxMessageService.markFailed(messageModel.id(), e);
                failed += 1;
            } catch (Exception e) {
                log.error("[job={}] Unexpected error", JOB_NAME, e);
                failed += 1;
            }
            scanned += 1;
        }
        log.info("[job={}] Finished. Result: scanned={}, send={}, failed={}", JOB_NAME, scanned, send, failed);
    }

}