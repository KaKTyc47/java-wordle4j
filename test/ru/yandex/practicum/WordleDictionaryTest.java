package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class WordleDictionaryTest {

    @Test
    void contains_exactMatchOnly_noNormalizationInside() {
        WordleDictionary dict = new WordleDictionary(List.of("семга", "герой", "гонка"));

        assertTrue(dict.contains("семга"),  "чистое слово из словаря — есть");
        assertFalse(dict.contains("Сёмга"), "грязное слово — нет: словарь не чистит, точное совпадение");
        assertFalse(dict.contains("кот"),    "не пятибуквенное — загрузчик выкинул, в словаре нет");
        assertFalse(dict.contains("тетрадь"), "7 букв — тоже нет");
    }
}
