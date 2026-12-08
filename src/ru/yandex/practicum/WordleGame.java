package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.List;

public class WordleGame {

    private final String answer;
    private int remainingAttempts;
    private final WordleDictionary dictionary;
    private final List<String> previousWords = new ArrayList<>();
    private final List<String> previousHints = new ArrayList<>();

    public WordleGame(WordleDictionary dictionary, String answer) {
        this.dictionary = dictionary;
        this.answer = answer;
        this.remainingAttempts = 6;
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }

    public boolean isWon() {
        return previousWords.contains(answer);
    }

    public boolean isLost() {
        return remainingAttempts == 0 && !isWon();
    }

    public String playTurn(String word) throws WordNotFoundInDictionary {
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary();
        }
        String hint = hintFor(word, answer);
        previousWords.add(word);
        previousHints.add(hint);
        remainingAttempts--;
        return hint;
    }

    public static String hintFor(String word, String answer) {
        char[] hint = new char[5];
        boolean[] used = new boolean[5];

        for (int i = 0; i < 5; i++) {
            used[i] = false;
        }

        for (int i = 0; i < 5; i++) {
            if (word.charAt(i) == answer.charAt(i)) {
                hint[i] = '+';
                used[i] = true;
            }
        }

        for (int i = 0; i < 5; i++) {
            if (hint[i] != 0) {
                continue;
            }
            char c = word.charAt(i);
            boolean found = false;
            for (int j = 0; j < 5; j++) {
                if (!used[j] && answer.charAt(j) == c) {
                    found = true;
                    used[j] = true;
                    break;
                }
            }
            hint[i] = found ? '^' : '-';
        }

        return new String(hint);
    }

    public String suggestHintWord() {
        List<String> candidates = new ArrayList<>();
        for (int i = 0; i < dictionary.size(); i++) {
            String candidate = dictionary.getWord(i);
            if (!previousWords.contains(candidate) && consistentWithHistory(candidate)) {
                candidates.add(candidate);
            }
        }
        if (candidates.isEmpty()) {
            return answer;
        }
        return candidates.get(0);
    }

    private boolean consistentWithHistory(String candidate) {
        for (int i = 0; i < previousWords.size(); i++) {
            if (!hintFor(previousWords.get(i), candidate).equals(previousHints.get(i))) {
                if (previousWords.size() != previousHints.size()) {
                    throw new IllegalStateException("история слов и подсказок разошлась");
                }
                return false;
            }
        }
        return true;
    }
}