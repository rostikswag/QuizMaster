package ru.study.quiz;

/** Текст находится в XML. У каждого вопроса четыре варианта с индексами 0–3. */
final class Question {
    final int textId;
    final int correct;
    final int imageId;

    Question(int textId, int correct, int imageId) {
        this.textId = textId;
        this.correct = correct;
        this.imageId = imageId;
    }

    static Question[] forTopic(boolean memes) {
        if (memes) {
            return new Question[] {
                new Question(R.array.meme_1, 1, R.drawable.meme_1),
                new Question(R.array.meme_2, 2, R.drawable.meme_2),
                new Question(R.array.meme_3, 0, R.drawable.meme_3),
                new Question(R.array.meme_4, 3, R.drawable.meme_4),
                new Question(R.array.meme_5, 1, R.drawable.meme_5),
                new Question(R.array.meme_6, 2, R.drawable.meme_6),
                new Question(R.array.meme_7, 3, R.drawable.meme_7),
                new Question(R.array.meme_8, 0, R.drawable.meme_8),
                new Question(R.array.meme_9, 1, R.drawable.meme_9),
                new Question(R.array.meme_10, 2, R.drawable.meme_10)
            };
        }
        // Ноль в третьем аргументе означает, что картинка не нужна.
        return new Question[] {
            new Question(R.array.it_1, 2, 0),
            new Question(R.array.it_2, 0, 0),
            new Question(R.array.it_3, 3, 0),
            new Question(R.array.it_4, 1, 0),
            new Question(R.array.it_5, 2, 0),
            new Question(R.array.it_6, 0, 0),
            new Question(R.array.it_7, 1, 0),
            new Question(R.array.it_8, 3, 0),
            new Question(R.array.it_9, 2, 0),
            new Question(R.array.it_10, 1, 0)
        };
    }
}
