package org.sg01.example.fc.fcs.controller;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.job.OutboxPollerJob;
import org.sg01.example.fc.fcs.job.StaleOutboxMessageJob;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
@RequiredArgsConstructor
class OutboxDebugController {

    private final OutboxPollerJob outboxPollerJob;
    private final StaleOutboxMessageJob staleOutboxMessageJob;

    @PostMapping("/dev/jobs/outbox/run-once")
    public ResponseEntity<String> runOnce() {
        outboxPollerJob.handlerInner();
        return ResponseEntity.ok("triggered");
    }

    @PostMapping("/dev/jobs/outbox-stale/run-once")
    public ResponseEntity<String> staleRunOnce() {
        staleOutboxMessageJob.handlerInner();
        return ResponseEntity.ok("triggered");
    }

}