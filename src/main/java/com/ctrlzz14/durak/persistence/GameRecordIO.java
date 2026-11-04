package com.ctrlzz14.durak.persistence;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Чтение и запись сохранённых партий в JSON.
 */
public final class GameRecordIO {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .findAndAddModules()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private GameRecordIO() {
    }

    /**
     * Записывает партию в JSON-файл.
     *
     * @param record сохраняемая партия
     * @param path путь к файлу
     * @throws IOException если файл не удалось записать
     */
    public static void write(GameRecord record, Path path) throws IOException {
        Objects.requireNonNull(record, "Запись партии не должна быть null");
        Objects.requireNonNull(path, "Путь не должен быть null");
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(writer, record);
        }
    }

    /**
     * Читает партию из JSON-файла.
     *
     * @param path путь к файлу
     * @return сохранённая партия
     * @throws IOException если файл не удалось прочитать
     */
    public static GameRecord read(Path path) throws IOException {
        Objects.requireNonNull(path, "Путь не должен быть null");
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return MAPPER.readValue(reader, GameRecord.class);
        }
    }

    /**
     * Возвращает JSON-представление партии.
     *
     * @param record партия
     * @return JSON
     * @throws IOException если сериализация не удалась
     */
    public static String toJson(GameRecord record) throws IOException {
        return MAPPER.writerWithDefaultPrettyPrinter()
                .writeValueAsString(Objects.requireNonNull(record, "Запись партии не должна быть null"));
    }

    /**
     * Читает партию из JSON-строки.
     *
     * @param json JSON
     * @return партия
     * @throws IOException если JSON некорректен
     */
    public static GameRecord fromJson(String json) throws IOException {
        return MAPPER.readValue(Objects.requireNonNull(json, "JSON не должен быть null"), GameRecord.class);
    }
}
