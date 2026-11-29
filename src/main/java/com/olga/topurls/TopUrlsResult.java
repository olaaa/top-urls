package com.olga.topurls;

import java.util.List;

/* Топ URL от самого частого к менее частому и сколько строк прочитано и пропущено */
public record TopUrlsResult(List<UrlCount> top, long totalLines, long skippedLines) {
}
