package org.sg01.example.fc.fcs.model;

public record FileEventModel(
        String fileId,
        String sourcePath,
        String targetBucket,
        String targetPath
) {
}
