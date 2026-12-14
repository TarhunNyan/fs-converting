package org.sg01.example.fs.fcs.model;

public record FileEventModel(
        String fileId,
        String sourcePath,
        String targetBucket,
        String targetPath
) {
}
