package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class WordleGameTest {

    @Test
    void playTurn_validWordCounts_turnThrowsOnUnknown() throws Exception {
        WordleDictionary dict = new WordleDictionary(List.of("герой", "гонка", "семга"));
        WordleGame game = new WordleGame(dict, "герой");

        assertEquals(6, game.getRemainingAttempts(), "до хода попыток 6");

        String hint = game.playTurn("гонка");
        assertNotNull(hint);
        assertEquals(5, game.getRemainingAttempts(), "после хода попыток 5");

        WordNotFoundInDictionary ex = assertThrows(
                WordNotFoundInDictionary.class,
                () -> game.playTurn("котик"));
        assertEquals(5, game.getRemainingAttempts(), "после исключения попыток всё ещё 5");
    }

    @Test
    void hintFor_matchesExactAndMisplaced_andSpentLetters() {
        assertEquals("+++--", WordleGame.hintFor("гонец", "гонка"));
        assertEquals("+++-+", WordleGame.hintFor("гонга", "гонка"));
        assertEquals("+++++", WordleGame.hintFor("гонка", "гонка"));
        assertEquals("^^^^+", WordleGame.hintFor("кнгоа", "гонка"));
    }

    @Test
    void suggestHintWord_respectsHistory_keepsAnswer_avoidsRepeat() throws Exception {
        WordleDictionary dict = new WordleDictionary(List.of("гонка", "гонец", "герой", "семга"));
        WordleGame game = new WordleGame(dict, "гонка");

        String firstHint = game.suggestHintWord();
        assertTrue(dict.contains(firstHint), "подсказка до ходов — слово из словаря");
        assertFalse(firstHint.isEmpty(), "подсказка не пустая");

        game.playTurn("гонец");
        String hint = game.suggestHintWord();

        assertEquals("гонка", hint, "ответ обязан вернуться, если фильтр не оставил других");
        assertNotEquals("гонец", hint, "уже введённое слово не подсказывается повторно");
    }

    @Test
    void gameEnds_winOnExactAnswer_lossOnAttemptsExhausted() throws Exception {
        WordleDictionary dict = new WordleDictionary(List.of("гонка", "гонец"));
        WordleGame wonGame = new WordleGame(dict, "гонка");

        assertFalse(wonGame.isWon(), "до ходов не выиграно");
        wonGame.playTurn("гонка");
        assertTrue(wonGame.isWon(), "после ввода ответа — выиграно");

        WordleGame lostGame = new WordleGame(dict, "гонка");
        for (int i = 0; i < 6; i++) {
            lostGame.playTurn("гонец");
        }
        assertTrue(lostGame.isLost(), "попытки исчерпаны без ответа — проигрыш");
    }
}