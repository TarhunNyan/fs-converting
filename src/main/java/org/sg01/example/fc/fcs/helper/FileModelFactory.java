package org.sg01.example.fc.fcs.helper;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.model.FileModel;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Path;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;

@RequiredArgsConstructor
public class FileModelFactory {

    private final FileTypeService fileTypeService;

    public FileModel ofResource(String path) {
        try {
            URL url = getClass().getResource(path);
            assertNotNull(url, path + " not fount in resources");
            URLConnection connection = url.openConnection();
            long fileSize = connection.getContentLengthLong();
            // TODO: да-да, утечка потому что непонятно кто должен закрывать стрим. подумаю об это потом
            return new FileModel.FileStreamModel(Path.of(path), fileTypeService.of(path), getClass().getResourceAsStream(path), fileSize);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
