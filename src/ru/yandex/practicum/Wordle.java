package ru.yandex.practicum;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;

public class Wordle {

    public static void main(String[] args) {
        PrintWriter log;
        try {
            log = new PrintWriter("wordle.log", "UTF-8");
        } catch (FileNotFoundException | UnsupportedEncodingException e) {
            System.err.println("ошибка запуска: не удалось создать лог-файл: " + e.getMessage());
            return;
        }

        try (PrintWriter autoLog = log) {
            WordleDictionaryLoader loader = new WordleDictionaryLoader();
            WordleDictionary dictionary = loader.load("words_ru.txt");
            log.println("словарь загружен, слов=" + dictionary.size());

            String answer = dictionary.getWord((int) (Math.random() * dictionary.size()));
            log.println("слово выбрано из словаря, слов=" + dictionary.size());
            WordleGame game = new WordleGame(dictionary, answer, log);

            try (Scanner scanner = new Scanner(System.in)) {

                while (!game.isWon() && !game.isLost()) {
                    System.out.println("осталось попыток: " + game.getRemainingAttempts());
                    System.out.print("Введите ваш вариант загаданного слова: ");
                    String input = scanner.nextLine();

                    if (input == null || input.isBlank()) {
                        log.println("подсказка запрошена");
                        System.out.println(game.suggestHintWord());
                        continue;
                    }

                    String word = WordleDictionary.normalize(input);
                    if (word.length() != WordleDictionary.WORD_LENGTH) {
                        System.out.println("слово должно состоять из пяти букв");
                        continue;
                    }
                    if (!word.matches("[а-яё]{" + WordleDictionary.WORD_LENGTH + "}")) {
                        System.out.println("слово должно быть из русских букв");
                        continue;
                    }

                    try {
                        String hint = game.playTurn(word);
                        StringBuilder line = new StringBuilder("> ");
                        line.append(word);
                        System.out.println(line);
                        StringBuilder hintLine = new StringBuilder("> ");
                        hintLine.append(hint);
                        System.out.println(hintLine);
                    } catch (WordNotFoundInDictionary e) {
                        log.println("отклонено: слово=" + word);
                        System.out.println("такого слова нет в словаре, попробуйте другое");
                    }

                    System.out.println("осталось попыток: " + game.getRemainingAttempts());
                }

                StringBuilder end = new StringBuilder("# загаданное слово: ");
                end.append(answer);
                System.out.println(end);
                System.out.println(game.isWon() ? "вы выиграли" : "вы проиграли");

                StringBuilder logEnd = new StringBuilder("игра завершена: результат=");
                logEnd.append(game.isWon() ? "выигрыш" : "проигрыш")
                        .append(" осталось_попыток=").append(game.getRemainingAttempts());
                log.println(logEnd);

            }

        } catch (WordNotFoundInDictionary e) {
            log.println("игровая ошибка долетела до catch: " + e.getClass().getSimpleName());
        } catch (DictionaryLoadException e) {
            log.println("ошибка загрузки словаря: " + e.getMessage());
        } catch (RuntimeException e) {
            log.println("внутренняя ошибка: " + e.getMessage());
        }
    }
}