package com.olga.topurls.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/* Запись лога для теста во временную папку */
public final class LogFiles {

    private LogFiles() {
    }

    public static Path write(Path directory, List<String> logLines) throws IOException {
        Path logPath = directory.resolve("access.log");
        Files.write(logPath, logLines);
        return logPath;
    }
}
