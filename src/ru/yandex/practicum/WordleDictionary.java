package ru.yandex.practicum;

import java.util.List;

public class WordleDictionary {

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
}
