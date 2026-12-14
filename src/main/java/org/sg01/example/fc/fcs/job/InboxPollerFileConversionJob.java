package org.sg01.example.fc.fcs.job;

import lombok.extern.slf4j.Slf4j;
import org.sg01.example.fc.fcs.exception.DownloadException;
import org.sg01.example.fc.fcs.exception.UploadException;
import org.sg01.example.fc.fcs.model.ConversionTaskModel;
import org.sg01.example.fc.fcs.service.ConversionEventProcessor;
import org.sg01.example.fc.fcs.service.ConversionTaskService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Component
public class InboxPollerFileConversionJob {

    private final String JOB_NAME = "InboxPollerFileConversionJob";

    private final ConversionTaskService conversionTaskService;
    private final ThreadPoolTaskExecutor conversionExecutor;
    private final ConversionEventProcessor conversionEventProcessor;
    private final boolean isJobEnabled;

    public InboxPollerFileConversionJob(
            ConversionTaskService conversionTaskService,
            ThreadPoolTaskExecutor conversionExecutor,
            ConversionEventProcessor conversionEventProcessor,
            @Value("${app.conversion.job-enabled:true}") boolean isJobEnabled
    ) {
        this.conversionTaskService = conversionTaskService;
        this.conversionExecutor = conversionExecutor;
        this.conversionEventProcessor = conversionEventProcessor;
        this.isJobEnabled = isJobEnabled;
    }

    @Scheduled(fixedDelayString = "${app.conversion.job-delay-ms:1000}")
    public void handler() {
        if (isJobEnabled) {
            handlerInner();
        }
    }

    public void handlerInner() {
        log.info("[job={}] Started", JOB_NAME);
        int freeSlots = conversionExecutor
                .getThreadPoolExecutor()
                .getQueue()
                .remainingCapacity();
        Set<ConversionTaskModel> conversionTaskModelSet = conversionTaskService.takeAndLockTasks(freeSlots);
        log.debug("[job={}] Poller picked messages(count={})", JOB_NAME, conversionTaskModelSet.size());

        Set<Long> rejected = new HashSet<>();
        for(ConversionTaskModel task : conversionTaskModelSet) {
            try {
                conversionExecutor.execute(() -> {
                    try {
                        log.info("[task={}] Start task", task.id());
                        conversionEventProcessor.convertAndUpload(task);
                        log.info("[task={}] Try finish", task.id());
                        conversionEventProcessor.tryFinish(task);
                        log.info("[task={}] Task success", task.id());
                    } catch (DownloadException | UploadException e) {
                        log.info("[task={}] Conversion failed", task.id(), e);
                        conversionEventProcessor.tryFail(task, e);
                    } catch (Exception ex) {
                        log.error("[task={}] tryFail itself failed", task.id(), ex);
                    } finally {
                        log.info("[task={}] Task finished", task.id());
                    }
                });
            } catch (RejectedExecutionException e) {
                rejected.add(task.id());
            }
        }

        conversionTaskService.unlock(rejected);

        Set<Long> conversedTaskModelIdSet = conversionTaskModelSet
                .stream()
                .map(ConversionTaskModel::id)
                .collect(Collectors.toSet());
        conversedTaskModelIdSet.removeAll(rejected);
        log.info("[job={}] Finished. Result: put in executor={}, rejected={}", JOB_NAME, conversedTaskModelIdSet, rejected);
    }

}
