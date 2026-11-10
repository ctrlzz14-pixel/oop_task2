package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.support.BotGames;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Сохранение партии в JSON")
class GameRecordIOTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("записывает и читает партию без потерь")
    void writesAndReadsRecord() throws IOException {
        GameEngine engine = BotGames.play(3, 123L);
        GameRecord expected = SnapshotMapper.toRecord(engine);
        Path file = tempDir.resolve("game.json");

        GameRecordIO.write(expected, file);
        GameRecord actual = GameRecordIO.read(file);

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("сохраняет в читаемом UTF-8 JSON")
    void writesReadableJson() throws IOException {
        GameEngine engine = BotGames.play(3, 5L);
        Path file = tempDir.resolve("nested").resolve("game.json");

        GameRecordIO.write(SnapshotMapper.toRecord(engine), file);

        assertTrue(Files.exists(file));
        String json = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"state\""));
        assertTrue(json.contains("\"journal\""));
        assertTrue(json.contains("\"moves\""));
        assertTrue(json.contains("\"players\""));
        assertTrue(json.contains("\"HEARTS\""));
    }
}
