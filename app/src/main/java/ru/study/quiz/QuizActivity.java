package ru.study.quiz;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Build;
import android.window.OnBackInvokedDispatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

public class QuizActivity extends BaseActivity {
    private static final int[] ANSWERS = {
        R.id.answer_0, R.id.answer_1, R.id.answer_2, R.id.answer_3
    };
    private QuizGame game;
    private boolean memes;
    private int title;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::goBack);
        }
        memes = getIntent().getBooleanExtra("memes", true);
        title = memes ? R.string.memes : R.string.it;
        game = new QuizGame(Question.forTopic(memes));
        if (state != null) {
            game.restore(state.getInt("index"), state.getInt("score"), state.getInt("selected"));
        }
        if (game.isFinished()) showResult();
        else openQuestions();
    }

    private void openQuestions() {
        setContentView(R.layout.activity_quiz);
        label(R.id.title).setText(title);
        findViewById(R.id.back).setOnClickListener(v -> askToLeave());
        findViewById(R.id.next).setOnClickListener(v -> {
            game.next();
            if (game.isFinished()) showResult();
            else showQuestion();
        });
        for (int i = 0; i < ANSWERS.length; i++) {
            int option = i;
            findViewById(ANSWERS[i]).setOnClickListener(v -> {
                if (game.answer(option)) showFeedback();
            });
        }
        showQuestion();
    }

    private void showQuestion() {
        Question q = game.current();
        String[] parts = getResources().getStringArray(q.textId);
        label(R.id.number).setText(getString(R.string.progress, game.index() + 1, game.total()));
        progress(game.index() + 1);
        ImageView photo = findViewById(R.id.photo);
        photo.setVisibility(q.imageId == 0 ? View.GONE : View.VISIBLE);
        if (q.imageId != 0) {
            photo.setClipToOutline(true);
            photo.setImageResource(q.imageId);
            photo.setContentDescription(getString(R.string.image_desc, game.index() + 1));
        }
        label(R.id.question).setText(parts[0]);
        for (int i = 0; i < ANSWERS.length; i++) {
            Button button = findViewById(ANSWERS[i]);
            String letter = String.valueOf((char) ('A' + i));
            button.setText(getString(R.string.answer, letter, parts[i + 1]));
            button.setBackgroundResource(R.drawable.answer);
            button.setTextColor(getColor(R.color.ink));
            button.setEnabled(true);
        }
        findViewById(R.id.feedback).setVisibility(View.GONE);
        findViewById(R.id.scroll).scrollTo(0, 0);
        if (game.selected() >= 0) showFeedback();
    }

    private void showFeedback() {
        Question q = game.current();
        String[] parts = getResources().getStringArray(q.textId);
        boolean right = game.selected() == q.correct;
        for (int id : ANSWERS) findViewById(id).setEnabled(false);
        highlight(q.correct, R.drawable.right, R.color.good);
        if (!right) highlight(game.selected(), R.drawable.wrong, R.color.bad);

        TextView verdict = label(R.id.verdict);
        verdict.setTextColor(getColor(right ? R.color.good : R.color.bad));
        verdict.setText(right ? getString(R.string.correct)
                : getString(R.string.mistake, parts[q.correct + 1]));
        label(R.id.explanation).setText(parts[5]);
        label(R.id.next).setText(game.index() + 1 == game.total()
                ? R.string.show_result : R.string.next);
        findViewById(R.id.feedback).setVisibility(View.VISIBLE);
        ScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.smoothScrollTo(0, scroll.getChildAt(0).getHeight()));
    }

    private void showResult() {
        String key = memes ? "best_memes" : "best_it";
        if (game.score() > prefs.getInt(key, -1)) {
            prefs.edit().putInt(key, game.score()).apply();
        }
        setContentView(R.layout.activity_result);
        label(R.id.topic).setText(title);
        int message = game.score() == game.total() ? R.string.perfect
                : game.score() * 2 >= game.total() ? R.string.nice : R.string.practice;
        label(R.id.summary).setText(message);
        label(R.id.score).setText(getString(R.string.score, game.score(), game.total()));
        label(R.id.best).setText(bestText(memes, game.total()));
        progress(game.score());
        findViewById(R.id.home).setOnClickListener(v -> finish());
        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.again).setOnClickListener(v -> {
            game = new QuizGame(Question.forTopic(memes));
            openQuestions();
        });
    }

    private void progress(int count) {
        ProgressBar bar = findViewById(R.id.progress);
        bar.setMax(game.total());
        bar.setProgress(count);
    }

    private TextView label(int id) { return findViewById(id); }

    private void highlight(int index, int background, int color) {
        TextView view = label(ANSWERS[index]);
        view.setBackgroundResource(background);
        view.setTextColor(getColor(color));
    }

    private void askToLeave() {
        if (game.index() == 0 && game.selected() == -1) {
            finish();
            return;
        }
        new AlertDialog.Builder(this).setTitle(R.string.exit).setMessage(R.string.lose)
                .setPositiveButton(R.string.leave, (dialog, which) -> finish())
                .setNegativeButton(R.string.stay, null).show();
    }

    @Override public void onBackPressed() { goBack(); }

    private void goBack() {
        if (game.isFinished()) finish();
        else askToLeave();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("index", game.index());
        state.putInt("score", game.score());
        state.putInt("selected", game.selected());
    }
}
