package ru.study.quiz;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Icon;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

/** Квадратная миниатюра хранится только в каталоге приложения. */
final class CustomShortcut {
    private static final String ID = "quiz_photo";
    private static final int SIZE = 192;

    static File file(Context context) {
        return new File(context.getFilesDir(), "shortcut.png");
    }

    static Bitmap read(Context context) {
        File saved = file(context);
        return saved.exists() ? BitmapFactory.decodeFile(saved.getPath()) : null;
    }

    static void save(Context context, Uri uri) throws IOException {
        Bitmap source;
        if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.Source input = ImageDecoder.createSource(context.getContentResolver(), uri);
            source = ImageDecoder.decodeBitmap(input, (decoder, info, src) -> {
                int side = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                decoder.setTargetSampleSize(Math.max(1, side / 512));
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        } else {
            // На Android 8 сначала читаем размеры, затем уменьшенную копию.
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream input = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(input, null, options);
            }
            options.inJustDecodeBounds = false;
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 768) {
                options.inSampleSize *= 2;
            }
            try (InputStream input = context.getContentResolver().openInputStream(uri)) {
                source = BitmapFactory.decodeStream(input, null, options);
            }
        }
        if (source == null) throw new IOException("Image not readable");
        Bitmap square = ThumbnailUtils.extractThumbnail(source, SIZE, SIZE);
        AtomicFile target = new AtomicFile(file(context));
        FileOutputStream out = target.startWrite();
        try {
            if (!square.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new IOException();
            target.finishWrite(out);
        } catch (IOException | RuntimeException e) {
            target.failWrite(out);
            throw e;
        }
    }

    // Системное окно предлагает закрепить ярлык. Пользователь подтверждает действие.
    static int pin(Context context) {
        ShortcutManager manager = context.getSystemService(ShortcutManager.class);
        if (manager == null || !manager.isRequestPinShortcutSupported()) return R.string.no_pin;
        Bitmap image = read(context);
        if (image == null) return R.string.photo_error;
        Intent launch = new Intent(context, MainActivity.class).setAction(Intent.ACTION_VIEW);
        ShortcutInfo info = new ShortcutInfo.Builder(context, ID)
                .setShortLabel(context.getString(R.string.app_name))
                .setIcon(Icon.createWithBitmap(image)).setIntent(launch).build();
        for (ShortcutInfo item : manager.getPinnedShortcuts()) {
            if (item.getId().equals(ID) && item.isEnabled()) {
                return manager.updateShortcuts(Collections.singletonList(info))
                        ? R.string.update : R.string.pin_error;
            }
        }
        return manager.requestPinShortcut(info, null) ? 0 : R.string.pin_error;
    }
}
