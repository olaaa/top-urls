package com.olga.topurls;

import java.io.IOException;
import java.nio.file.Path;

/* Решение, когда карта счётчиков помещается в память: один проход по логу и Top-K по карте */
public final class InMemoryTopUrls {

    private InMemoryTopUrls() {
    }

    public static TopUrlsResult find(Path logPath, int topSize) throws IOException {
        LogCounts logCounts = UrlCounter.countLog(logPath);
        return new TopUrlsResult(
                TopK.top(logCounts.countsByUrl(), topSize),
                logCounts.totalLines(),
                logCounts.skippedLines());
    }
}
