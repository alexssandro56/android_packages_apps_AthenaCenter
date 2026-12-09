/*
 * SPDX-FileCopyrightText: The ATHENA Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.athena.center;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/** The ROM features Athena Center links to. A feature not in this build is left out. */
final class Shortcuts {

    static final class Shortcut {
        final int icon;
        final int title;
        final int summary;
        final String pkg;
        final String activity; // null: the app's launcher activity

        Shortcut(int icon, int title, int summary, String pkg, String activity) {
            this.icon = icon;
            this.title = title;
            this.summary = summary;
            this.pkg = pkg;
            this.activity = activity;
        }

        /** The intent that opens it, or null when it is not installed. */
        Intent intent(Context context) {
            PackageManager pm = context.getPackageManager();
            Intent intent;
            if (activity == null) {
                intent = pm.getLaunchIntentForPackage(pkg);
            } else {
                intent = new Intent(Intent.ACTION_MAIN)
                        .setComponent(new ComponentName(pkg, activity));
                if (pm.resolveActivity(intent, 0) == null) intent = null;
            }
            if (intent != null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return intent;
        }
    }

    static final Shortcut[] ALL = {
        new Shortcut(R.drawable.ic_game_mode,
                R.string.feature_pentas, R.string.feature_pentas_summary,
                "org.yasvara.pentas", null),
        new Shortcut(R.drawable.ic_feature_optimizer,
                R.string.feature_optimizer, R.string.feature_optimizer_summary,
                "com.lunaris.optimizer", null),
        new Shortcut(R.drawable.ic_feature_charging,
                R.string.feature_charging, R.string.feature_charging_summary,
                "dev.fakhrads.bypasscharging", "dev.fakhrads.bypasscharging.MainActivity"),
        new Shortcut(R.drawable.ic_feature_weather,
                R.string.feature_weather, R.string.feature_weather_summary,
                "org.omnirom.omnijaws", "org.omnirom.omnijaws.ui.WeatherDashboardActivity"),
        new Shortcut(R.drawable.ic_feature_updates,
                R.string.feature_updates, R.string.feature_updates_summary,
                "org.lineageos.updater", "org.lineageos.updater.UpdatesActivity"),
    };

    private Shortcuts() {}
}
