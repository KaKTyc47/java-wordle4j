package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class WordleDictionaryLoaderTest {

    @Test
    void load_keepsOnlyFiveLetterWordsAndNormalizes_throwsOnEmpty() throws Exception {
        Path temp = Files.createTempFile("words", ".txt");
        Files.writeString(temp, "кот\nтетрадь\nСёмга\n");

        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        WordleDictionary dict = loader.load(temp.toString());

        assertNotNull(dict);
        assertEquals(1, dict.size(), "в словаре должно остаться ровно одно слово");
        assertEquals("семга", dict.getWord(0), "Сёмга -> семга: через normalize");

        Path empty = Files.createTempFile("empty", ".txt");
        Files.writeString(empty, "");
        DictionaryLoadException ex = assertThrows(
                DictionaryLoadException.class,
                () -> loader.load(empty.toString()));
        assertEquals("словарь пуст: " + empty.toString(), ex.getMessage());
    }
}
