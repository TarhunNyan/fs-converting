package org.sg01.example.fc.fcs.job;

import lombok.extern.slf4j.Slf4j;
import org.sg01.example.fc.fcs.enums.OutboxMessageStatus;
import org.sg01.example.fc.fcs.model.OutboxMessageModel;
import org.sg01.example.fc.fcs.service.OutboxMessageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

@Slf4j
@Component
public class StaleOutboxMessageJob {

    private final String JOB_NAME = "StaleOutboxMessageJob";

    private final OutboxMessageService outboxMessageService;
    private final int BATCH_SIZE;
    private final Duration STALE_THRESHOLD;
    private final boolean isJobEnabled;

    public StaleOutboxMessageJob(
            OutboxMessageService outboxMessageService,
            @Value("${app.outbox.stale-batch-size:100}") int BATCH_SIZE,
            @Value("${app.outbox.stale-threshold:PT10M}") Duration STALE_THRESHOLD,
            @Value("${app.outbox.job-enabled:true}") boolean isJobEnabled
    ) {
        this.outboxMessageService = outboxMessageService;
        this.BATCH_SIZE = BATCH_SIZE;
        this.STALE_THRESHOLD = STALE_THRESHOLD;
        this.isJobEnabled = isJobEnabled;
    }

    @Scheduled(fixedDelayString = "${app.outbox.stale-job-delay:PT1M}")
    public void handler() {
        if (isJobEnabled) {
            handlerInner();
        }
    }

    public void handlerInner() {
        log.info("[job={}] Started", JOB_NAME);
        Instant threshold = Instant.now().minus(STALE_THRESHOLD);

        int offset = 0;
        int restarted = 0;
        int scanned = 0;

        while (true) {
            log.info("[job={}] Find stale tasks", JOB_NAME);
            Set<OutboxMessageModel> staleSet = outboxMessageService.findStale(
                    OutboxMessageStatus.IN_PROCESS, threshold,
                    PageRequest.of(offset / BATCH_SIZE, BATCH_SIZE)
            );
            if (staleSet.isEmpty()) {
                log.info("[job={}] Not found staled tasks", JOB_NAME);
                break;
            }

            for (OutboxMessageModel messageModel : staleSet) {
                scanned++;
                try {
                    String taskRestartReason = "stale IN_PROGRESS > " + STALE_THRESHOLD;
                    restarted += outboxMessageService.restartStale(messageModel, taskRestartReason);
                } catch (Exception e) {
                    log.error("[job={}] Failed to restart stale task with id={}", JOB_NAME, messageModel.id(), e);
                }
            }

            if (staleSet.size() < BATCH_SIZE) {
                log.info("[job={}] All found staled task is processed", JOB_NAME);
                break;
            }
            offset += BATCH_SIZE;
        }

        log.info("[job={}] Finished. Result: scanned={}, restarted={}, failed={}", JOB_NAME, scanned, restarted, scanned - restarted);
    }
}