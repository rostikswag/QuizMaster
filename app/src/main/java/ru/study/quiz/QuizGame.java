package ru.study.quiz;

/** Правила одной попытки. Класс не зависит от кнопок или экрана Android. */
final class QuizGame {
    private final Question[] questions;
    private int index;
    private int score;
    private int selected = -1; // Пока пользователь не выбрал вариант.

    QuizGame(Question[] questions) {
        this.questions = questions;
    }

    Question current() { return questions[index]; }
    int index() { return index; }
    int total() { return questions.length; }
    int score() { return score; }
    int selected() { return selected; }
    boolean isFinished() { return index == total(); }

    boolean answer(int option) {
        if (isFinished() || selected != -1 || option < 0 || option >= 4) return false;
        selected = option;
        if (option == current().correct) score++;
        return true;
    }

    void next() {
        if (isFinished() || selected == -1) return;
        index++;
        selected = -1;
    }

    // Восстановление после поворота экрана без повторного начисления балла.
    void restore(int index, int score, int selected) {
        this.index = index;
        this.score = score;
        this.selected = selected;
    }
}
