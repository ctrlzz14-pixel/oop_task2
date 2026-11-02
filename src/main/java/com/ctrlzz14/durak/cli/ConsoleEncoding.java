package com.ctrlzz14.durak.cli;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Кодировка консоли и подготовка терминала к выводу текста.
 *
 * <p>Приложение всегда печатает текст в UTF-8: это единственная кодировка, в
 * которой представлены и русский текст, и любые символы. Но старая консоль
 * Windows по умолчанию работает в однобайтовой кодовой странице (например,
 * 866), поэтому UTF-8-байты в ней превращаются в «кракозябры». Чтобы этого не
 * было, при запуске консоль переводится в UTF-8 командой {@code chcp 65001}.</p>
 *
 * <p>Если переключить кодовую страницу не удалось (например, вывод
 * перенаправлен в файл или в конвейер), текст всё равно пишется в UTF-8:
 * так его правильно прочитают и терминалы, и инструменты, ожидающие UTF-8.</p>
 */
public final class ConsoleEncoding {

    /** Кодовая страница Windows, соответствующая UTF-8. */
    public static final int UTF_8_CODE_PAGE = 65001;

    private static final Pattern CODE_PAGE = Pattern.compile("(\\d+)");

    private static final AtomicInteger ORIGINAL_CODE_PAGE = new AtomicInteger(-1);

    private ConsoleEncoding() {
    }

    /**
     * Возвращает кодировку, в которой приложение печатает текст.
     *
     * @return всегда UTF-8
     */
    public static Charset outputCharset() {
        return StandardCharsets.UTF_8;
    }

    /**
     * Готовит консоль к выводу UTF-8.
     *
     * <p>На Windows кодовая страница консоли переключается на 65001, если она
     * ещё не переключена. На других операционных системах и при перенаправленном
     * выводе ничего не меняется.</p>
     *
     * @return {@code true}, если консоль работает в UTF-8
     */
    public static boolean prepareConsole() {
        OptionalInt codePage = consoleCodePage();
        if (codePage.isEmpty()) {
            return !isWindows();
        }
        if (codePage.getAsInt() == UTF_8_CODE_PAGE) {
            return true;
        }
        ORIGINAL_CODE_PAGE.set(codePage.getAsInt());
        return switchCodePage(UTF_8_CODE_PAGE);
    }

    /**
     * Возвращает исходную кодовую страницу консоли и восстанавливает её.
     *
     * <p>Метод вызывается при завершении приложения, чтобы не оставлять
     * консоль пользователя в изменённом состоянии.</p>
     */
    public static void restoreConsole() {
        int original = ORIGINAL_CODE_PAGE.getAndSet(-1);
        if (original > 0) {
            switchCodePage(original);
        }
    }

    /**
     * Возвращает кодировку, в которой ожидается ввод игрока.
     *
     * <p>Если консоль работает в UTF-8, ввод читается как UTF-8. Иначе
     * используется кодовая страница консоли: именно в ней терминал передаёт
     * напечатанные игроком символы.</p>
     *
     * @return кодировка ввода
     */
    public static Charset inputCharset() {
        OptionalInt codePage = consoleCodePage();
        if (codePage.isEmpty()) {
            return nativeCharset();
        }
        if (codePage.getAsInt() == UTF_8_CODE_PAGE) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName("cp" + codePage.getAsInt());
        } catch (RuntimeException e) {
            return nativeCharset();
        }
    }

    /**
     * Возвращает кодовую страницу консоли Windows.
     *
     * @return кодовая страница либо пустое значение, если определить не удалось
     */
    public static OptionalInt consoleCodePage() {
        if (!isWindows()) {
            return OptionalInt.empty();
        }
        try {
            Process process = new ProcessBuilder("cmd", "/c", "chcp")
                    .redirectErrorStream(true)
                    .redirectInput(ProcessBuilder.Redirect.PIPE)
                    .start();
            // служебный процесс не должен читать стандартный ввод игры
            process.getOutputStream().close();
            byte[] output = process.getInputStream().readAllBytes();
            process.waitFor();
            Matcher matcher = CODE_PAGE.matcher(new String(output, StandardCharsets.ISO_8859_1));
            int codePage = -1;
            while (matcher.find()) {
                codePage = Integer.parseInt(matcher.group(1));
            }
            return codePage > 0 ? OptionalInt.of(codePage) : OptionalInt.empty();
        } catch (IOException | InterruptedException | NumberFormatException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return OptionalInt.empty();
        }
    }

    private static boolean switchCodePage(int codePage) {
        try {
            Process process = new ProcessBuilder("cmd", "/c", "chcp", String.valueOf(codePage))
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .redirectInput(ProcessBuilder.Redirect.PIPE)
                    .start();
            // служебный процесс не должен читать стандартный ввод игры
            process.getOutputStream().close();
            return process.waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static Charset nativeCharset() {
        String nativeEncoding = System.getProperty("native.encoding");
        if (nativeEncoding == null || nativeEncoding.isBlank()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(nativeEncoding);
        } catch (RuntimeException e) {
            return StandardCharsets.UTF_8;
        }
    }
}
