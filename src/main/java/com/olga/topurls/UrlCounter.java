package com.olga.topurls;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/* Подсчёт ключей: файл читается построчно, в памяти одна строка и карта счётчиков, а не весь файл */
public final class UrlCounter {

    private UrlCounter() {
    }

    /* Считает строки access-лога; битые строки пропускаются и считаются отдельно */
    public static LogCounts countLog(Path logPath) throws IOException {
        Map<String, Long> countsByUrl = new HashMap<>();
        long totalLines = 0;
        long skippedLines = 0;
        try (BufferedReader reader = Files.newBufferedReader(logPath)) {
            String logLine;
//            for (String logLine = reader.readLine(); logLine != null; logLine = reader.readLine()) {
            while ((logLine = reader.readLine()) != null) {
                totalLines++;
                Optional<String> url = AccessLogParser.urlOf(logLine);
                if (url.isPresent()) {
                    countsByUrl.merge(url.get(), 1L, Long::sum);
                } else {
                    skippedLines++;
                }
            }
        }
        return new LogCounts(countsByUrl, totalLines, skippedLines);
    }

    /* Считает файл части после хеш-партиционирования: каждая строка в нём уже ключ */
    public static Map<String, Long> countKeys(Path partPath) throws IOException {
        Map<String, Long> countsByUrl = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(partPath)) {
            String url;
            while ((url = reader.readLine()) != null) {
                countsByUrl.merge(url, 1L, Long::sum);
            }
        }
        return countsByUrl;
    }
}
