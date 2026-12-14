package org.sg01.example.fs.fcs.service;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.sg01.example.fs.fcs.dto.ConversionEventDTO;
import org.sg01.example.fs.fcs.entity.InboxMessage;
import org.sg01.example.fs.fcs.enums.FileType;
import org.sg01.example.fs.fcs.enums.TaskStatus;
import org.sg01.example.fs.fcs.exception.DownloadException;
import org.sg01.example.fs.fcs.exception.UploadException;
import org.sg01.example.fs.fcs.helper.FileModelService;
import org.sg01.example.fs.fcs.helper.FileTypeService;
import org.sg01.example.fs.fcs.model.ConversionTaskModel;
import org.sg01.example.fs.fcs.model.FileModel;
import org.sg01.example.fs.fcs.model.InboxEnvelope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

@Slf4j
@Service
public class ConversionEventProcessor {

    private final ConversionTaskService conversionTaskService;
    private final InboxMessageService inboxMessageService;
    private final OutboxMessageService outboxMessageService;
    private final MinioClient minioClient;
    private final FileTypeService fileTypeService;
    private final ConverterProcessor converterProcessor;
    private final FileModelService fileModelService;
    private final String SOURCE_BUCKET;
    private final String TARGET_BUCKET;

    public ConversionEventProcessor(
            ConversionTaskService conversionTaskService,
            InboxMessageService inboxMessageService,
            OutboxMessageService outboxMessageService,
            MinioClient minioClient,
            FileTypeService fileTypeService,
            ConverterProcessor converterProcessor,
            FileModelService fileModelService,
            @Value("${app.minio.source-bucket}") String SOURCE_BUCKET,
            @Value("${app.minio.target-bucket}") String TARGET_BUCKET
    ) {
        this.conversionTaskService = conversionTaskService;
        this.inboxMessageService = inboxMessageService;
        this.outboxMessageService = outboxMessageService;
        this.minioClient = minioClient;
        this.fileTypeService = fileTypeService;
        this.converterProcessor = converterProcessor;
        this.fileModelService = fileModelService;
        this.SOURCE_BUCKET = SOURCE_BUCKET;
        this.TARGET_BUCKET = TARGET_BUCKET;
    }

    @Transactional
    public Optional<ConversionTaskModel> tryStart(InboxEnvelope<ConversionEventDTO> envelope) {
        ConversionEventDTO event = envelope.value();
        Optional<InboxMessage> inboxMessageOpt = inboxMessageService.tryCreate(envelope);
        if (inboxMessageOpt.isEmpty()) {
            return Optional.empty();
        }
        InboxMessage inboxMessage = inboxMessageOpt.get();
        ConversionTaskModel task = conversionTaskService.createTask(event, inboxMessage.getId());
        return Optional.of(task);
    }

    public void convertAndUpload(ConversionTaskModel task) throws DownloadException, UploadException {
        String downloadObjectName = task.sourcePath();
        log.info("[task={}] Start download file from bucket={} and key={}", task.id(), SOURCE_BUCKET, downloadObjectName);
        byte[] sourceBytes = downloadFile(SOURCE_BUCKET, downloadObjectName);
        log.info("[task={}] Download success", task.id());

        log.info("[task={}] Start converting", task.id());
        FileModel.FileInMemoryModel fileModel = new FileModel.FileInMemoryModel(
                Path.of(task.sourcePath()),
                fileTypeService.of(task.sourcePath()),
                sourceBytes
        );
        FileModel converted = converterProcessor.convert(fileModel, task.conversionTypeTarget());
        log.info("[task={}] Converting finish", task.id());

        String uploadObjectName = fileModelService.extractMetaPath(converted).toString();
        log.info("[task={}] Start upload file from bucket={} and key={}", task.id(), TARGET_BUCKET, uploadObjectName);
        uploadFile(converted, TARGET_BUCKET, uploadObjectName);
        log.info("[task={}] Upload success", task.id());
    }

    @Transactional
    public void tryFinish(ConversionTaskModel task) {
        boolean updated = conversionTaskService.transition(
                task.id(), TaskStatus.IN_PROGRESS, TaskStatus.DONE
        );
        if (!updated) {
            log.info("[task={}] tryFinish skipped: not IN_PROGRESS", task.id());
            return;
        }
        outboxMessageService.enqueueConversionDone(task);
    }

    public void tryFail(ConversionTaskModel task, Throwable cause) {
        boolean updated = conversionTaskService.tryFail(task, cause.getMessage());
        if (!updated) {
            log.warn("[task={}] tryFail skipped: not IN_PROGRESS", task.id());
        }
    }

    private byte[] downloadFile(String bucket, String objectName) {
        GetObjectArgs getObjectArgs = GetObjectArgs
                .builder()
                .bucket(bucket)
                .object(objectName)
                .build();
        try (InputStream in = minioClient.getObject(getObjectArgs)) {
            return in.readAllBytes();
        } catch (ServerException | InsufficientDataException | ErrorResponseException | IOException | NoSuchAlgorithmException | InvalidKeyException | InvalidResponseException | XmlParserException | InternalException e) {
            throw new DownloadException(e);
        }
    }

    private void uploadFile(FileModel fileModel, String bucket, String objectName) {
        FileType convertedFileType = fileModelService.extractFileType(fileModel);
        try (InputStream in = fileModelService.getInputStream(fileModel)) {
            minioClient.putObject(
                    PutObjectArgs
                            .builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(in, fileModelService.getContentLength(fileModel), -1)
                            .contentType(fileTypeService.fileTypeToContentType(convertedFileType))
                            .build());
        } catch (IOException | ServerException | InsufficientDataException | ErrorResponseException | NoSuchAlgorithmException | InvalidKeyException | InvalidResponseException | XmlParserException | InternalException e) {
            throw new UploadException(e);
        }
    }

}
