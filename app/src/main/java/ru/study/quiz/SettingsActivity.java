package ru.study.quiz;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

public class SettingsActivity extends BaseActivity {
    private static final int PICK_IMAGE = 7;
    private static final int[] ICONS = {R.id.violet, R.id.mint, R.id.orange};

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        option(R.id.light, !dark, () -> prefs.edit().putBoolean("dark", false).apply());
        option(R.id.dark, dark, () -> prefs.edit().putBoolean("dark", true).apply());
        option(R.id.ru, language.equals("ru"), () -> prefs.edit().putString("language", "ru").apply());
        option(R.id.en, language.equals("en"), () -> prefs.edit().putString("language", "en").apply());

        for (int i = 0; i < ICONS.length; i++) {
            int choice = i;
            findViewById(ICONS[i]).setOnClickListener(v -> changeIcon(choice));
        }
        markIcon();
        findViewById(R.id.choose).setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(pick, PICK_IMAGE);
        });
        findViewById(R.id.pin).setOnClickListener(v -> runTask(true, null));
        findViewById(R.id.reset).setOnClickListener(v -> {
            if (CustomShortcut.file(this).delete()) message(R.string.custom_reset);
            showPhoto();
        });
        showPhoto();
    }

    private void option(int id, boolean selected, Runnable save) {
        View view = findViewById(id);
        view.setSelected(selected);
        view.setOnClickListener(v -> {
            if (!selected) {
                save.run();
                recreate();
            }
        });
    }

    private void markIcon() {
        int current = prefs.getInt("icon", 0);
        for (int i = 0; i < ICONS.length; i++) findViewById(ICONS[i]).setSelected(i == current);
    }

    private void changeIcon(int choice) {
        try {
            LauncherIcon.change(this, choice);
            prefs.edit().putInt("icon", choice).apply();
            markIcon();
        } catch (RuntimeException error) {
            message(R.string.icon_error);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_IMAGE && result == RESULT_OK && data != null && data.getData() != null) {
            runTask(false, data.getData());
        }
    }

    private void showPhoto() {
        Bitmap photo = CustomShortcut.read(this);
        ImageView preview = findViewById(R.id.preview);
        preview.setClipToOutline(true);
        preview.setImageBitmap(photo);
        int visibility = photo == null ? View.GONE : View.VISIBLE;
        preview.setVisibility(visibility);
        findViewById(R.id.pin).setVisibility(visibility);
        findViewById(R.id.reset).setVisibility(visibility);
    }

    // Декодирование фото и запрос к рабочему столу могут занять время.
    private void runTask(boolean pin, Uri uri) {
        setBusy(true);
        new Thread(() -> {
            int status = 0;
            try {
                if (pin) status = CustomShortcut.pin(this);
                else CustomShortcut.save(this, uri);
            } catch (Exception error) {
                status = pin ? R.string.pin_error : R.string.photo_error;
            }
            int result = status;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                setBusy(false);
                showPhoto();
                if (result != 0) message(result);
            });
        }).start();
    }

    private void setBusy(boolean busy) {
        findViewById(R.id.choose).setEnabled(!busy);
        findViewById(R.id.pin).setEnabled(!busy);
        findViewById(R.id.reset).setEnabled(!busy);
    }

    private void message(int id) {
        Toast.makeText(this, id, Toast.LENGTH_LONG).show();
    }
}
