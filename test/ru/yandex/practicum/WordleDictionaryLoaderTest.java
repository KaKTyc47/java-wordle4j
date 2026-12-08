package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class WordleDictionaryLoaderTest {

    @Test
    void load_keepsOnlyFiveLetterWordsAndNormalizes() throws Exception {
        Path temp = Files.createTempFile("words", ".txt");
        Files.writeString(temp, "кот\nтетрадь\nСёмга\n");

        WordleDictionaryLoader loader = new WordleDictionaryLoader();
        WordleDictionary dict = loader.load(temp.toString());

        assertNotNull(dict);
        assertEquals(1, dict.size(), "в словаре должно остаться ровно одно слово");
        assertEquals("семга", dict.getWord(0), "Сёмга -> семга: нижний регистр, ё->е");
    }
}
