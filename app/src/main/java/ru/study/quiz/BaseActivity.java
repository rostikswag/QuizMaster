package ru.study.quiz;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsetsController;
import java.util.Locale;

abstract class BaseActivity extends Activity {
    SharedPreferences prefs;
    boolean dark;
    String language;

    // Выбираем ресурсы до того, как Android создаст элементы экрана.
    @Override protected void attachBaseContext(Context base) {
        prefs = base.getSharedPreferences("quiz", MODE_PRIVATE);
        language = prefs.getString("language", "ru");
        dark = prefs.getBoolean("dark", false);
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(Locale.forLanguageTag(language));
        int mode = dark ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | mode;
        super.attachBaseContext(base.createConfigurationContext(config));
    }

    @Override protected void onPostCreate(Bundle state) {
        super.onPostCreate(state);
        // Поддерживаем контраст часов и батареи при смене темы.
        if (Build.VERSION.SDK_INT >= 30) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) controller.setSystemBarsAppearance(dark ? 0 : light, light);
        } else {
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            decor.setSystemUiVisibility(dark ? flags & ~light : flags | light);
        }
    }

    String bestText(boolean memes, int total) {
        int best = prefs.getInt(memes ? "best_memes" : "best_it", -1);
        if (best < 0) return getString(R.string.no_best);
        return getString(R.string.best, best, total);
    }
}
