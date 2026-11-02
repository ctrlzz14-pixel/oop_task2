package com.ctrlzz14.durak.cli;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Кодировка консоли")
class ConsoleEncodingTest {

    @Test
    @DisplayName("текст печатается в UTF-8")
    void printsInUtf8() {
        assertEquals(StandardCharsets.UTF_8, ConsoleEncoding.outputCharset());
    }

    @Test
    @DisplayName("кодировка ввода всегда известна")
    void resolvesInputCharset() {
        Charset charset = ConsoleEncoding.inputCharset();

        assertNotNull(charset);
        assertTrue(charset.canEncode());
        assertTrue(charset.newEncoder().canEncode("Черви"));
    }

    @Test
    @DisplayName("консоль готовится к выводу UTF-8 без ошибок")
    void preparesConsole() {
        ConsoleEncoding.prepareConsole();

        assertTrue(ConsoleEncoding.consoleCodePage().isPresent()
                || !System.getProperty("os.name", "").toLowerCase().contains("win"));
    }
}
