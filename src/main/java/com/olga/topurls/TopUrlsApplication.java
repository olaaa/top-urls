package com.olga.topurls;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/* Печатает топ URL в access-логе: в памяти или с хеш-партиционированием */
public final class TopUrlsApplication {

    private TopUrlsApplication() {
    }

    public static void main(String[] args) throws IOException {
        CliOptions options;
        try {
            options = CliOptions.parse(args);
        } catch (IllegalArgumentException badArguments) {
            System.err.println(badArguments.getMessage());
            System.err.println(CliOptions.USAGE);
            System.exit(2);
            return;
        }
        TopUrlsResult result = options.partitioned() ? findPartitioned(options) : findInMemory(options);
        print(options, result);
    }

    private static TopUrlsResult findInMemory(CliOptions options) throws IOException {
        return InMemoryTopUrls.find(options.logPath(), options.topSize());
    }

    /* Без --work-dir части пишутся во временную папку, которая удаляется после подсчёта */
    private static TopUrlsResult findPartitioned(CliOptions options) throws IOException {
        if (options.workDirectory() != null) {
            Files.createDirectories(options.workDirectory());
            return PartitionedTopUrls.find(options.logPath(), options.workDirectory(), options.partCount(), options.topSize());
        }
        Path temporaryDirectory = Files.createTempDirectory("top-urls-parts");
        try {
            return PartitionedTopUrls.find(options.logPath(), temporaryDirectory, options.partCount(), options.topSize());
        } finally {
            Files.deleteIfExists(temporaryDirectory);
        }
    }

    private static void print(CliOptions options, TopUrlsResult result) {
        String mode = options.partitioned() ? "частей: " + options.partCount() : "в памяти";
        System.out.printf("Топ-%d URL в %s (%s):%n", options.topSize(), options.logPath(), mode);
        List<UrlCount> top = result.top();
        for (int place = 0; place < top.size(); place++) {
            UrlCount urlCount = top.get(place);
            System.out.printf("%2d. %-28s %d%n", place + 1, urlCount.url(), urlCount.count());
        }
        System.out.printf("Строк: %d, пропущено битых: %d%n", result.totalLines(), result.skippedLines());
    }
}
