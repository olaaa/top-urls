package com.olga.topurls;

import java.util.Optional;

/*
 * Достаёт ключ из строки access-лога в стандартном формате Nginx и Apache:
 *
 * 127.0.0.1 - - [29/Nov/2026:07:00:00 +0300] "GET /api/users/5?expand=roles HTTP/1.1" 200 512 "-" "curl/8.7.1"
 *
 * Если разбить строку по пробелу, метод с открывающей кавычкой — шестое поле, путь — седьмое.
 * Ключ — метод и путь без параметров после ?: GET /api/users/5.
 * Метод входит в ключ: GET /api/users/5 и DELETE /api/users/5 — разные эндпоинты.
 */
public final class AccessLogParser {

    private static final int METHOD_FIELD = 5;
    private static final int PATH_FIELD = 6;

    private AccessLogParser() {
    }

    /* Пустой Optional — строка битая, её пропускают */
    public static Optional<String> urlOf(String logLine) {
        String[] fields = logLine.split(" ");
        if (fields.length <= PATH_FIELD) {
            return Optional.empty();
        }
        String quotedMethod = fields[METHOD_FIELD];
        String pathWithQuery = fields[PATH_FIELD];
        /* Запрос, который сервер не разобрал, записан как "-" — на месте пути тогда код ответа */
        if (quotedMethod.length() < 2 || quotedMethod.charAt(0) != '"' || !pathWithQuery.startsWith("/")) {
            return Optional.empty();
        }
        String method = quotedMethod.substring(1);
        int queryStart = pathWithQuery.indexOf('?');
        String path = queryStart < 0 ? pathWithQuery : pathWithQuery.substring(0, queryStart);
        return Optional.of(method + " " + path);
    }
}
