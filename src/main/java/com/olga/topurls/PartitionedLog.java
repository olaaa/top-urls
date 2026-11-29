package com.olga.topurls;

import java.nio.file.Path;
import java.util.List;

/* Файлы частей после раскладки и сколько строк лога прочитано и пропущено */
public record PartitionedLog(List<Path> partPaths, long totalLines, long skippedLines) {
}
