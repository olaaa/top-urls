package com.olga.topurls.support;

import java.util.Collections;
import java.util.List;

/* Строки access-лога для тестов */
public final class AccessLogLines {

    private AccessLogLines() {
    }

    /* Обычная строка с запросом вида GET /api/users/5 */
    public static String line(String request) {
        return "127.0.0.1 - - [29/Nov/2026:07:00:00 +0300] \"" + request + " HTTP/1.1\" 200 512 \"-\" \"curl/8.7.1\"";
    }

    public static List<String> repeated(String request, int times) {
        return Collections.nCopies(times, line(request));
    }

    /* Запрос, который сервер не смог разобрать: вместо строки запроса "-" */
    public static String badRequestLine() {
        return "10.0.0.8 - - [29/Nov/2026:07:00:02 +0300] \"-\" 400 0 \"-\" \"-\"";
    }

    /* Строка, обрезанная посередине */
    public static String truncatedLine() {
        return "10.0.0.9 - - [29/Nov/20";
    }
}
