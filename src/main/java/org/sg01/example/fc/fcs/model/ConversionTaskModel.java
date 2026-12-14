package org.sg01.example.fc.fcs.model;

import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.enums.TaskStatus;

import java.time.Instant;

public record ConversionTaskModel(
        Long id,
        TaskStatus status,
        int attempts,
        Instant createdAt,
        Instant updatedAt,
        Long inboxMessageId,
        String sourcePath,
        FileType conversionTypeTarget
) {

    public ConversionTaskModel {
        if (conversionTypeTarget == null) {
            conversionTypeTarget = FileType.PDF;
        }
    }

}
