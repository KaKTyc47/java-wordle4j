package ru.yandex.practicum;

import java.io.FileNotFoundException;
import java.io.IOException;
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

            String answer = dictionary.getWord((int) (Math.random() * dictionary.size()));
            WordleGame game = new WordleGame(dictionary, answer);

            Scanner scanner = new Scanner(System.in);

            while (!game.isWon() && !game.isLost()) {
                System.out.print("> ");
                String input = scanner.nextLine();

                if (input == null || input.trim().isEmpty()) {
                    System.out.println(game.suggestHintWord());
                    continue;
                }

                String word = input.trim().toLowerCase().replace('ё', 'е');

                if (word.length() != 5) {
                    System.out.println("слово должно состоять из пяти букв");
                    continue;
                }
                if (!word.matches("[а-яё]{5}")) {
                    System.out.println("слово должно быть из русских букв");
                    continue;
                }

                try {
                    String hint = game.playTurn(word);
                    System.out.println("> " + word);
                    System.out.println("> " + hint);
                } catch (WordNotFoundInDictionary e) {
                    System.out.println("такого слова нет в словаре, попробуйте другое");
                }

                System.out.println("осталось попыток: " + game.getRemainingAttempts());
            }

            System.out.println("# загаданное слово: " + answer);
            System.out.println(game.isWon() ? "вы выиграли" : "вы проиграли");

            scanner.close();

        } catch (WordNotFoundInDictionary e) {
            System.err.println("игровая ошибка: " + e.getClass().getSimpleName());
        } catch (IOException e) {
            System.err.println("ошибка загрузки словаря: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("внутренняя ошибка: " + e.getMessage());
        }
    }
}