package org.sg01.example.fc.fcs.service;

import lombok.extern.slf4j.Slf4j;
import org.sg01.example.fc.fcs.dto.ConversionEventDTO;
import org.sg01.example.fc.fcs.entity.ConversionTask;
import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.enums.TaskStatus;
import org.sg01.example.fc.fcs.helper.FileTypeService;
import org.sg01.example.fc.fcs.mapper.ConversionTaskMapper;
import org.sg01.example.fc.fcs.model.ConversionTaskModel;
import org.sg01.example.fc.fcs.repository.ConversionTaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ConversionTaskService {

    private final FileTypeService fileTypeService;
    private final ConversionTaskMapper conversionTaskMapper;
    private final ConversionTaskRepository conversionTaskRepository;
    private final int MAX_BATCH;
    private final int MAX_ATTEMPTS;

    public ConversionTaskService(
            FileTypeService fileTypeService,
            ConversionTaskMapper conversionTaskMapper,
            ConversionTaskRepository conversionTaskRepository,
            @Value("${app.conversion.job-max-batch:1000}") int MAX_BATCH,
            @Value("${app.conversion.job-max-attempts:10}") int MAX_ATTEMPTS
    ) {
        this.fileTypeService = fileTypeService;
        this.conversionTaskMapper = conversionTaskMapper;
        this.conversionTaskRepository = conversionTaskRepository;
        this.MAX_BATCH = MAX_BATCH;
        this.MAX_ATTEMPTS = MAX_ATTEMPTS;
    }

    @Transactional
    public ConversionTaskModel createTask(ConversionEventDTO eventDTO, Long inboxMessageId) {
        ConversionTask conversionTask = new ConversionTask();
        conversionTask.setStatus(TaskStatus.NEW);
        conversionTask.setInboxMessageId(inboxMessageId);
        conversionTask.setSourcePath(eventDTO.getSourcePath());
        conversionTask.setTargetFileType(fileTypeService.of(eventDTO.getTargetFileType(), FileType.PDF));
        conversionTaskRepository.save(conversionTask);
        return conversionTaskMapper.toModel(conversionTask);
    }

    @Transactional
    public Set<ConversionTaskModel> takeAndLockTasks(int freeSlots) {
        int batch = Math.min(freeSlots, MAX_BATCH);
        List<ConversionTask> tasks = conversionTaskRepository.findByStatus(
                TaskStatus.NEW,
                PageRequest.of(0, batch)
        );
        tasks.forEach(task -> task.setStatus(TaskStatus.IN_PROGRESS));
        conversionTaskRepository.saveAll(tasks);

        return tasks
                .stream()
                .map(conversionTaskMapper::toModel)
                .collect(Collectors.toSet());
    }

    @Transactional
    public void unlock(Set<Long> taskIds) {
        List<ConversionTask> tasks = conversionTaskRepository.findAllById(taskIds);
        tasks.forEach(task -> task.setStatus(TaskStatus.NEW));
        conversionTaskRepository.saveAll(tasks);
    }

    @Transactional
    public boolean transition(Long taskId, TaskStatus expected, TaskStatus next) {
        int updated = conversionTaskRepository.updateStatus(taskId, expected, next);
        if (updated == 0) {
            log.warn("[task={}] transition {} -> {} skipped: status changed concurrently", taskId, expected, next);
            return false;
        }
        log.info("[task={}] transition {} -> {} ok", taskId, expected, next);
        return true;
    }

    @Transactional
    public boolean tryFail(ConversionTaskModel task, String error) {
        int attempts = task.attempts() + 1;
        TaskStatus next = attempts >= MAX_ATTEMPTS ? TaskStatus.FAILED : TaskStatus.NEW;

        int updated = conversionTaskRepository.updateStatusWithAttempts(task.id(), TaskStatus.IN_PROGRESS, next, attempts, error);
        if (updated == 0) {
            return false;
        }
        return true;
    }

    @Transactional(readOnly = true)
    public Set<ConversionTaskModel> findStale(TaskStatus status, Instant threshold, Pageable pageable) {
        return conversionTaskRepository
                .findByStatusAndUpdatedAtBefore(status, threshold, pageable)
                .stream()
                .map(conversionTaskMapper::toModel)
                .collect(Collectors.toSet());
    }

    @Transactional
    public int restartStale(ConversionTaskModel task, String reason) {
        int attemptsAfter = task.attempts() + 1;
        TaskStatus next = attemptsAfter >= MAX_ATTEMPTS ? TaskStatus.FAILED : TaskStatus.NEW;
        return conversionTaskRepository.restartStale(task.id(), TaskStatus.IN_PROGRESS, next, reason);
    }

}