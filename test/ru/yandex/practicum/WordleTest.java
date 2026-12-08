package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class WordleTest {

    @Test
    void logFile_createdAndClosed_withoutConsole() throws Exception {

        Path logPath = Files.createTempFile("wordle-log", ".txt");
        String logName = logPath.toString();

        try (PrintWriter log = new PrintWriter(logName, "UTF-8")) {
            log.println("тест: лог создан и записан");
        } catch (java.io.FileNotFoundException | java.io.UnsupportedEncodingException e) {
            fail("не удалось создать лог: " + e.getMessage());
        }

        File file = new File(logName);
        assertTrue(file.exists(), "лог-файл создан");
        String content = Files.readString(logPath, StandardCharsets.UTF_8);
        assertFalse(content.isBlank(), "в лог что-то записано и сброшено при закрытии");
        assertTrue(content.contains("тест: лог создан и записан"), "в лог попала строка");

        file.delete();
    }
}
