package com.basefw.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Files for upload tests. */
public final class FileHelper {

    private FileHelper() {
    }

    /** A file from src/test/resources/files, e.g. testFile("invoice.pdf"). */
    public static Path testFile(String name) {
        URL url = FileHelper.class.getClassLoader().getResource("files/" + name);
        if (url == null) {
            throw new IllegalArgumentException("No test file src/test/resources/files/" + name);
        }
        try {
            return Paths.get(url.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Creates a file under target/upload-files, for uploads that need a unique name or generated content. */
    public static Path createTempFile(String name, String content) {
        try {
            Path dir = Files.createDirectories(Paths.get("target", "upload-files"));
            return Files.write(dir.resolve(name), content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
