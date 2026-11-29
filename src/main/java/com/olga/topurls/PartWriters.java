package com.olga.topurls;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * Открытые на запись файлы частей. Один объект на все N файлов, чтобы закрыть их
 * через try-with-resources: иначе последние ключи останутся в буфере BufferedWriter
 * и не попадут на диск.
 */
final class PartWriters implements Closeable {

    private final List<BufferedWriter> writers;

    private PartWriters(List<BufferedWriter> writers) {
        this.writers = writers;
    }

    static PartWriters open(List<Path> partPaths) throws IOException {
        List<BufferedWriter> writers = new ArrayList<>(partPaths.size());
        PartWriters partWriters = new PartWriters(writers);
        try {
            for (Path partPath : partPaths) {
                writers.add(Files.newBufferedWriter(partPath));
            }
        } catch (IOException openFailure) {
            /* Если не открылся очередной файл, закрываем уже открытые */
            try {
                partWriters.close();
            } catch (IOException closeFailure) {
                openFailure.addSuppressed(closeFailure);
            }
            throw openFailure;
        }
        return partWriters;
    }

    void write(int partIndex, String url) throws IOException {
        BufferedWriter writer = writers.get(partIndex);
        writer.write(url);
        writer.newLine();
    }

    /* Закрывает все файлы, даже если какой-то не закрылся; первая ошибка — основная, остальные — подавленные */
    @Override
    public void close() throws IOException {
        IOException firstFailure = null;
        for (BufferedWriter writer : writers) {
            try {
                writer.close();
            } catch (IOException closeFailure) {
                if (firstFailure == null) {
                    firstFailure = closeFailure;
                } else {
                    firstFailure.addSuppressed(closeFailure);
                }
            }
        }
        if (firstFailure != null) {
            throw firstFailure;
        }
    }
}
