package walkbot.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Environment {

    private static final String COMMENT_PREFIX = "#";
    private static final char SEPARATOR = '=';
    private static final String BYTE_ORDER_MARK = "﻿";

    private final Map<String, String> variables;

    private Environment(Map<String, String> variables) {
        this.variables = Map.copyOf(variables);
    }

    public static Environment load(Path file) {
        Map<String, String> variables = new HashMap<>();
        if (Files.exists(file)) {
            variables.putAll(parse(readLines(file), file));
        }
        // настоящие переменные окружения важнее файла
        variables.putAll(System.getenv());
        return new Environment(variables);
    }

    public Optional<String> get(String name) {
        return Optional.ofNullable(variables.get(name)).filter(value -> !value.isBlank());
    }

    private static List<String> readLines(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать файл " + file
                    + ", проверьте права доступа и кодировку UTF-8", e);
        }
    }

    private static Map<String, String> parse(List<String> lines, Path file) {
        Map<String, String> variables = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            // некоторые редакторы на windows ставят в начало файла невидимую метку
            String line = lines.get(i).replace(BYTE_ORDER_MARK, "").strip();
            if (line.isEmpty() || line.startsWith(COMMENT_PREFIX)) {
                continue;
            }
            int separator = line.indexOf(SEPARATOR);
            if (separator <= 0) {
                // саму строку не показываем, в ней может быть токен
                throw new IllegalArgumentException("Ошибка в файле " + file + ", строка " + (i + 1)
                        + ": ожидается ИМЯ=значение");
            }
            variables.put(line.substring(0, separator).strip(), unquote(line.substring(separator + 1).strip()));
        }
        return variables;
    }

    private static String unquote(String value) {
        boolean quoted = value.length() > 1
                && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"));
        return quoted ? value.substring(1, value.length() - 1) : value;
    }
}
