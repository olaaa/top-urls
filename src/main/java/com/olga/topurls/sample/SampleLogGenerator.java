package com.olga.topurls.sample;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/*
 * Генератор небольшого access-лога для примеров и тестов.
 * Каждая строка отличается от остальных: время запроса растёт на секунду с каждой строкой.
 * Пути повторяются с перекосом — часть путей встречается часто, остальные редко, — чтобы был топ.
 * Около 1% строк — битые: запрос, который сервер не разобрал, и обрезанная строка.
 * Аргументы: <файл> [--lines N] [--seed S]; по умолчанию 1000 строк и seed 42.
 */
public final class SampleLogGenerator {

    private static final int DEFAULT_LINE_COUNT = 1_000;
    private static final long DEFAULT_SEED = 42;

    private static final List<String> FIXED_PATHS = List.of(
            "/", "/login", "/logout", "/health", "/api/v1/orders", "/api/v1/cart", "/api/v1/search");
    private static final int ITEM_COUNT = 200;
    private static final List<String> USER_AGENTS = List.of(
            "curl/8.7.1", "okhttp/4.12.0", "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_5)");
    private static final ZonedDateTime START_TIME = ZonedDateTime.of(2026, 11, 29, 7, 0, 0, 0, ZoneOffset.ofHours(3));
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    private SampleLogGenerator() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Использование: SampleLogGenerator <файл> [--lines N] [--seed S]");
            System.exit(2);
            return;
        }
        Path outputPath = Path.of(args[0]);
        int lineCount = DEFAULT_LINE_COUNT;
        long seed = DEFAULT_SEED;
        for (int argIndex = 1; argIndex + 1 < args.length; argIndex += 2) {
            switch (args[argIndex]) {
                case "--lines" -> lineCount = Integer.parseInt(args[argIndex + 1]);
                case "--seed" -> seed = Long.parseLong(args[argIndex + 1]);
                default -> throw new IllegalArgumentException("Неизвестный параметр " + args[argIndex]);
            }
        }
        Files.write(outputPath, generate(lineCount, seed));
        System.out.printf("Записано строк: %d в %s%n", lineCount, outputPath);
    }

    /* Один и тот же seed даёт один и тот же лог */
    public static List<String> generate(int lineCount, long seed) {
        Random random = new Random(seed);
        List<String> logLines = new ArrayList<>(lineCount);
        for (int lineIndex = 0; lineIndex < lineCount; lineIndex++) {
            String time = TIME_FORMAT.format(START_TIME.plusSeconds(lineIndex));
            String clientIp = "10.0." + random.nextInt(4) + "." + (1 + random.nextInt(254));
            if (random.nextInt(100) == 0) {
                logLines.add(brokenLine(clientIp, time, random));
            } else {
                logLines.add(validLine(clientIp, time, random));
            }
        }
        return logLines;
    }

    private static String validLine(String clientIp, String time, Random random) {
        String method = methodOf(random);
        String path = pathOf(random);
        if (random.nextInt(5) == 0) {
            path = path + "?page=" + (1 + random.nextInt(5));
        }
        int status = switch (method) {
            case "POST" -> 201;
            case "DELETE" -> 204;
            default -> 200;
        };
        int bodyBytes = status == 204 ? 0 : 100 + random.nextInt(5_000);
        String userAgent = USER_AGENTS.get(random.nextInt(USER_AGENTS.size()));
        return clientIp + " - - [" + time + "] \"" + method + " " + path + " HTTP/1.1\" "
                + status + " " + bodyBytes + " \"-\" \"" + userAgent + "\"";
    }

    /* Два вида битых строк: запрос, который сервер не разобрал, и строка, обрезанная посередине */
    private static String brokenLine(String clientIp, String time, Random random) {
        if (random.nextBoolean()) {
            return clientIp + " - - [" + time + "] \"-\" 400 0 \"-\" \"-\"";
        }
        return (clientIp + " - - [" + time + "] \"GET /api/v1/ord").substring(0, 30);
    }

    private static String methodOf(Random random) {
        int roll = random.nextInt(100);
        if (roll < 85) {
            return "GET";
        }
        if (roll < 95) {
            return "POST";
        }
        return "DELETE";
    }

    /* Половина запросов — к постоянным путям, половина — к товарам /api/v1/items/{id} */
    private static String pathOf(Random random) {
        if (random.nextBoolean()) {
            return FIXED_PATHS.get(skewedIndex(FIXED_PATHS.size(), random));
        }
        return "/api/v1/items/" + (1 + skewedIndex(ITEM_COUNT, random));
    }

    /*
     * Индекс от 0 до bound − 1 с перекосом к маленьким: bound в случайной степени от 0 до 1.
     * Индекс 0 выпадает чаще всего, большие индексы — редко.
     */
    private static int skewedIndex(int bound, Random random) {
        return (int) Math.pow(bound, random.nextDouble()) - 1;
    }
}
