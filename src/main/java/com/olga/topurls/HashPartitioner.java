package com.olga.topurls;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * Хеш-партиционирование: ключ каждой строки лога дописывается в файл части
 * с номером Math.floorMod(url.hashCode(), partCount). Один и тот же ключ всегда даёт
 * один и тот же номер, поэтому все его строки оказываются в одной части,
 * и счётчик ключа полностью считается внутри неё.
 */
public final class HashPartitioner {

    private HashPartitioner() {
    }

    /* floorMod, а не %: hashCode бывает отрицательным, а % от отрицательного числа даёт отрицательный остаток */
    public static int partIndexOf(String url, int partCount) {
        return Math.floorMod(url.hashCode(), partCount);
    }

    /* В файл части пишется уже ключ, а не строка лога: части меньше, и второй проход не разбирает строку заново */
    public static PartitionedLog split(Path logPath, Path workDirectory, int partCount) throws IOException {
        if (partCount <= 0) {
            throw new IllegalArgumentException("Число частей должно быть больше нуля: " + partCount);
        }
        List<Path> partPaths = new ArrayList<>(partCount);
        for (int partIndex = 0; partIndex < partCount; partIndex++) {
            partPaths.add(workDirectory.resolve("part-" + partIndex));
        }
        long totalLines = 0;
        long skippedLines = 0;
        try (PartWriters partWriters = PartWriters.open(partPaths);
             BufferedReader reader = Files.newBufferedReader(logPath)) {
            String logLine;
            while ((logLine = reader.readLine()) != null) {
                totalLines++;
                Optional<String> url = AccessLogParser.urlOf(logLine);
                if (url.isPresent()) {
                    partWriters.write(partIndexOf(url.get(), partCount), url.get());
                } else {
                    skippedLines++;
                }
            }
        }
        return new PartitionedLog(partPaths, totalLines, skippedLines);
    }
}
