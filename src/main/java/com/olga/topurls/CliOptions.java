package com.olga.topurls;

import java.nio.file.Path;

/*
 * Аргументы командной строки:
 * <лог> [--top N] [--parts N] [--work-dir папка]
 * Без --parts — подсчёт в памяти, с --parts — хеш-партиционирование на N частей.
 */
record CliOptions(Path logPath, int topSize, int partCount, Path workDirectory) {

    static final String USAGE = "Использование: top-urls <лог> [--top N] [--parts N] [--work-dir папка]";

    private static final int DEFAULT_TOP_SIZE = 10;

    boolean partitioned() {
        return partCount > 0;
    }

    static CliOptions parse(String[] args) {
        if (args.length == 0) {
            throw new IllegalArgumentException("Не указан лог");
        }
        Path logPath = Path.of(args[0]);
        int topSize = DEFAULT_TOP_SIZE;
        int partCount = 0;
        Path workDirectory = null;
        for (int argIndex = 1; argIndex < args.length; argIndex += 2) {
            String option = args[argIndex];
            if (argIndex + 1 >= args.length) {
                throw new IllegalArgumentException("Нет значения у " + option);
            }
            String value = args[argIndex + 1];
            switch (option) {
                case "--top" -> topSize = positiveInt(option, value);
                case "--parts" -> partCount = positiveInt(option, value);
                case "--work-dir" -> workDirectory = Path.of(value);
                default -> throw new IllegalArgumentException("Неизвестный параметр " + option);
            }
        }
        return new CliOptions(logPath, topSize, partCount, workDirectory);
    }

    private static int positiveInt(String option, String value) {
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException notNumber) {
            throw new IllegalArgumentException(option + " должен быть числом: " + value);
        }
        if (number <= 0) {
            throw new IllegalArgumentException(option + " должен быть больше нуля: " + value);
        }
        return number;
    }
}
