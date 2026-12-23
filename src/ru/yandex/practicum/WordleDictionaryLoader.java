package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WordleDictionaryLoader {

    public WordleDictionary load(String fileName) throws DictionaryLoadException {
        List<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = WordleDictionary.normalize(line);
                if (line.length() == WordleDictionary.WORD_LENGTH) {
                    words.add(line);
                }
            }
        } catch (IOException e) {
            throw new DictionaryLoadException("не удалось прочитать словарь: " + fileName, e);
        }
        if (words.isEmpty()) {
            throw new DictionaryLoadException("словарь пуст: " + fileName, null);
        }
        return new WordleDictionary(words);
    }
}
