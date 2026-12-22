package ru.study.quiz;

import org.junit.Test;
import static org.junit.Assert.*;

public class QuizGameTest {
    private final Question[] questions = {new Question(1, 1, 0), new Question(2, 0, 0)};
    private final QuizGame game = new QuizGame(questions);

    @Test public void cannotSkip() {
        game.next();
        assertEquals(0, game.index());
    }

    @Test public void onePointEvenIfTappedTwice() {
        assertTrue(game.answer(1));
        assertFalse(game.answer(1));
        assertEquals(1, game.score());
    }

    @Test public void wrongAnswerIsFinal() {
        assertTrue(game.answer(3));
        assertFalse(game.answer(1));
        assertEquals(0, game.score());
        game.next();
        assertEquals(-1, game.selected());
    }

    @Test public void invalidOptionDoesNotLockQuestion() {
        assertFalse(game.answer(-1));
        assertFalse(game.answer(4));
        assertTrue(game.answer(1));
    }

    @Test public void endsAfterLastAnswer() {
        game.answer(1);
        game.next();
        assertFalse(game.isFinished());
        game.answer(0);
        game.next();
        assertTrue(game.isFinished());
        assertFalse(game.answer(0));
        game.next();
        assertEquals(2, game.score());
        assertEquals(2, game.index());
    }

    @Test public void rotationDoesNotAwardExtraPoints() {
        game.answer(1);
        QuizGame copy = new QuizGame(questions);
        copy.restore(game.index(), game.score(), game.selected());
        assertFalse(copy.answer(1));
        assertEquals(1, copy.score());
        copy.next();
        assertEquals(1, copy.index());
    }

    @Test public void bothTopicsHaveValidKeysAndImages() {
        for (boolean memes : new boolean[]{true, false}) {
            Question[] topic = Question.forTopic(memes);
            assertEquals(10, topic.length);
            for (Question q : topic) {
                assertTrue(q.correct >= 0 && q.correct < 4);
                assertEquals(memes, q.imageId != 0);
            }
        }
    }
}
