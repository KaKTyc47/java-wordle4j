package ru.yandex.practicum;

import java.util.List;

public class WordleDictionary {

    public static final int WORD_LENGTH = 5;

    private final List<String> words;

    public WordleDictionary(List<String> words) {
        this.words = words;
    }

    public int size() {
        return words.size();
    }

    public String getWord(int index) {
        return words.get(index);
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    public static String normalize(String word) {
        return word.trim().toLowerCase().replace('ё', 'е');
    }
}