package com.olga.topurls;

import java.util.Map;

/* Счётчики по ключам после чтения лога и сколько строк прочитано и пропущено */
public record LogCounts(Map<String, Long> countsByUrl, long totalLines, long skippedLines) {
}
