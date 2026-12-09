package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class WordleGame {

    public static final int WORD_LENGTH = 5;
    public static final int MAX_ATTEMPTS = 6;

    private final String answer;
    private int remainingAttempts;
    private final WordleDictionary dictionary;
    private final List<String> previousWords = new ArrayList<>();
    private final List<String> previousHints = new ArrayList<>();
    private final PrintWriter log;

    public WordleGame(WordleDictionary dictionary, String answer, PrintWriter log) {
        this.dictionary = dictionary;
        this.answer = answer;
        this.remainingAttempts = MAX_ATTEMPTS;
        this.log = log;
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
        if (log != null) {
            StringBuilder sb = new StringBuilder("ход: слово=");
            sb.append(word).append(" подсказка=").append(hint).append(" осталось_попыток=").append(remainingAttempts);
            log.println(sb);
        }
        return hint;
    }

    public static String hintFor(String word, String answer) {
        char[] hint = new char[WORD_LENGTH];
        boolean[] used = new boolean[WORD_LENGTH];

        for (int i = 0; i < WORD_LENGTH; i++) {
            used[i] = false;
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (word.charAt(i) == answer.charAt(i)) {
                hint[i] = '+';
                used[i] = true;
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (hint[i] != 0) {
                continue;
            }
            char c = word.charAt(i);
            boolean found = false;
            for (int j = 0; j < WORD_LENGTH; j++) {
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
            if (!candidate.equals(answer)
                    && !previousWords.contains(candidate)
                    && consistentWithHistory(candidate)) {
                candidates.add(candidate);
            }
        }

        if (!candidates.isEmpty()) {
            String chosen = candidates.get(0);
            if (log != null) {
                StringBuilder sb = new StringBuilder("подсказка: слово=");
                sb.append(chosen);
                log.println(sb);
            }
            return chosen;
        }

        for (int i = 0; i < dictionary.size(); i++) {
            String fallback = dictionary.getWord(i);
            if (!fallback.equals(answer) && !previousWords.contains(fallback)) {
                if (log != null) {
                    StringBuilder sb = new StringBuilder("подсказка: слово=");
                    sb.append(fallback);
                    log.println(sb);
                }
                return fallback;
            }
        }
        String last = dictionary.getWord(0);
        if (log != null) {
            StringBuilder sb = new StringBuilder("подсказка: слово=");
            sb.append(last);
            log.println(sb);
        }
        return last;
    }

    private boolean consistentWithHistory(String candidate) {
        for (int i = 0; i < previousWords.size(); i++) {
            if (!hintFor(previousWords.get(i), candidate).equals(previousHints.get(i))) {
                if (previousWords.size() != previousHints.size()) {
                    if (log != null) {
                        log.println("внутренняя ошибка: история слов и подсказок разошлась");
                    }
                    throw new IllegalStateException("история слов и подсказок разошлась");
                }
                return false;
            }
        }
        return true;
    }
}