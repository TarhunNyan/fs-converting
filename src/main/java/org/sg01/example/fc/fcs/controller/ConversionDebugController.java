package org.sg01.example.fc.fcs.controller;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.job.InboxPollerFileConversionJob;
import org.sg01.example.fc.fcs.job.StaleConversionTaskJob;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
@RequiredArgsConstructor
class ConversionDebugController {

    private final InboxPollerFileConversionJob inboxPollerFileConversionJob;
    private final StaleConversionTaskJob staleConversionTaskJob;

    @PostMapping("/dev/jobs/conversion/run-once")
    public ResponseEntity<String> runOnce() {
        inboxPollerFileConversionJob.handlerInner();
        return ResponseEntity.ok("triggered");
    }

    @PostMapping("/dev/jobs/conversion-stale/run-once")
    public ResponseEntity<String> staleRunOnce() {
        staleConversionTaskJob.handlerInner();
        return ResponseEntity.ok("triggered");
    }

}