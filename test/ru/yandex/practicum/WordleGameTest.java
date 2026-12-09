package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class WordleGameTest {

    @Test
    void playTurn_validWordCounts_turnThrowsOnUnknown() throws Exception {
        WordleDictionary dict = new WordleDictionary(List.of("герой", "гонка", "семга"));
        WordleGame game = new WordleGame(dict, "герой", null);

        assertEquals(WordleGame.MAX_ATTEMPTS, game.getRemainingAttempts());

        String hint = game.playTurn("гонка");
        assertNotNull(hint);
        assertEquals(5, game.getRemainingAttempts());

        WordNotFoundInDictionary ex = assertThrows(
                WordNotFoundInDictionary.class,
                () -> game.playTurn("котик"));
        assertEquals(5, game.getRemainingAttempts());
    }

    @Test
    void hintFor_matchesExactAndMisplaced_andSpentLetters() {
        assertEquals("+++--", WordleGame.hintFor("гонец", "гонка"));
        assertEquals("+++-+", WordleGame.hintFor("гонга", "гонка"));
        assertEquals("+++++", WordleGame.hintFor("гонка", "гонка"));
        assertEquals("^^^^+", WordleGame.hintFor("кнгоа", "гонка"));
    }

    @Test
    void suggestHintWord_neverAnswer_neverHistory_consistentWhenPossible() throws Exception {
        WordleDictionary dict = new WordleDictionary(List.of("гонка", "гонец", "герой", "семга"));
        WordleGame game = new WordleGame(dict, "гонка", null);

        String first = game.suggestHintWord();
        assertTrue(dict.contains(first), "подсказка — слово из словаря");
        assertNotEquals("гонка", first, "не ответ, даже если ответ — первое слово словаря");

        game.playTurn("гонец");
        String second = game.suggestHintWord();
        assertNotEquals("гонка", second, "после хода кандидаты без answer → фолбэк не ответ");
        assertNotEquals("гонец", second, "не повторяет историю");
        assertTrue(dict.contains(second), "в словаре");
    }

    @Test
    void gameEnds_winOnExactAnswer_lossOnAttemptsExhausted() throws Exception {
        WordleDictionary dict = new WordleDictionary(List.of("гонка", "гонец"));
        WordleGame wonGame = new WordleGame(dict, "гонка", null);

        assertFalse(wonGame.isWon());
        wonGame.playTurn("гонка");
        assertTrue(wonGame.isWon());

        WordleGame lostGame = new WordleGame(dict, "гонка", null);
        for (int i = 0; i < 6; i++) {
            lostGame.playTurn("гонец");
        }
        assertTrue(lostGame.isLost());
    }
}