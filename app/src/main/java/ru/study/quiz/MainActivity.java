package ru.study.quiz;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

public class MainActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        findViewById(R.id.cover).setClipToOutline(true);
        findViewById(R.id.settings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.memes).setOnClickListener(v -> startQuiz(true));
        findViewById(R.id.it).setOnClickListener(v -> startQuiz(false));
    }

    private void startQuiz(boolean memes) {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra("memes", memes);
        startActivity(intent);
    }

    @Override protected void onResume() {
        super.onResume();
        // При возвращении из настроек нужно заново загрузить переводы и цвета.
        if (dark != prefs.getBoolean("dark", false)
                || !language.equals(prefs.getString("language", "ru"))) {
            recreate();
            return;
        }
        TextView memes = findViewById(R.id.record_memes);
        TextView it = findViewById(R.id.record_it);
        int memeCount = Question.forTopic(true).length;
        int itCount = Question.forTopic(false).length;
        TextView countMemes = findViewById(R.id.count_memes);
        TextView countIt = findViewById(R.id.count_it);
        countMemes.setText(getResources().getQuantityString(R.plurals.count, memeCount, memeCount));
        countIt.setText(getResources().getQuantityString(R.plurals.count, itCount, itCount));
        memes.setText(bestText(true, memeCount));
        it.setText(bestText(false, itCount));

        ImageView logo = findViewById(R.id.logo);
        logo.setClipToOutline(true);
        Bitmap photo = CustomShortcut.read(this);
        if (photo != null) logo.setImageBitmap(photo);
        else logo.setImageResource(LauncherIcon.images[prefs.getInt("icon", 0)]);
    }
}
