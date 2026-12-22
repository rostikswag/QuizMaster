package ru.study.quiz;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

final class LauncherIcon {
    static final int[] images = {
        R.drawable.icon_violet, R.drawable.icon_mint, R.drawable.icon_orange
    };
    private static final String[] names = {".IconViolet", ".IconMint", ".IconOrange"};

    // Сначала включаем новый значок, чтобы у приложения всегда оставался вход.
    static void change(Context context, int choice) {
        set(context, choice, PackageManager.COMPONENT_ENABLED_STATE_ENABLED);
        for (int i = 0; i < names.length; i++) {
            if (i != choice) set(context, i, PackageManager.COMPONENT_ENABLED_STATE_DISABLED);
        }
    }

    private static void set(Context context, int index, int state) {
        String name = context.getPackageName() + names[index];
        ComponentName alias = new ComponentName(context, name);
        context.getPackageManager().setComponentEnabledSetting(
                alias, state, PackageManager.DONT_KILL_APP);
    }
}
