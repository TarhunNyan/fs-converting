package org.sg01.example.fs.fcs.model;

import org.sg01.example.fs.fcs.enums.FileType;

import java.io.InputStream;
import java.nio.file.Path;

public sealed interface FileModel {

    public FileType fileType();

    public record FileStreamModel(
            Path metaPath,
            FileType fileType,
            InputStream inputStream,
            long contentSize
    ) implements FileModel {}

    public record FileInMemoryModel(
            Path metaPath,
            FileType fileType,
            byte[] content
    ) implements FileModel {}

    /**
     * Правильнее хранить на диске файлы не под настоящим именем
     * - в операционках есть ограничения на длины имен файлов
     * - использование кириллицы приводит иногда к проблемам
     *
     * @param path реальный путь к файлу на диске
     * @param metaPath путь к файлу, который ожидает пользователь(для одиночных реальное имя файла, для файлов в архве - путь внутри архива)
     * @param fileType тип файла
     */
    public record FileLocalModel(
            Path path,
            Path metaPath,
            FileType fileType,
            long contentSize
    ) implements FileModel {}

}
