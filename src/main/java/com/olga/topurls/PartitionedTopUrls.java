package com.olga.topurls;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
 * Решение, когда карта счётчиков всего лога не помещается в память:
 * 1. раскладка ключей по partCount файлам по хешу — HashPartitioner;
 * 2. подсчёт и топ каждой части по очереди: в памяти одновременно одна карта части;
 * 3. общий топ из маленьких топов частей той же кучей.
 * Ответ точный: ключ целиком живёт в одной части, а ключ из общего топа обязательно
 * входит в топ своей части.
 */
public final class PartitionedTopUrls {

    private PartitionedTopUrls() {
    }

    public static TopUrlsResult find(Path logPath, Path workDirectory, int partCount, int topSize) throws IOException {
        PartitionedLog partitionedLog = HashPartitioner.split(logPath, workDirectory, partCount);
        List<UrlCount> partTops = new ArrayList<>();
        for (Path partPath : partitionedLog.partPaths()) {
            Map<String, Long> partCounts = UrlCounter.countKeys(partPath);
            partTops.addAll(TopK.top(partCounts, topSize));
            /* Файл части больше не нужен */
            Files.delete(partPath);
        }
        return new TopUrlsResult(
                TopK.top(partTops, topSize),
                partitionedLog.totalLines(),
                partitionedLog.skippedLines());
    }
}
