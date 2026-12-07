/*
 * SPDX-FileCopyrightText: The ATHENA Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.athena.center;

import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Log;

/**
 * Modo Jogo: a set of system tweaks applied together and undone together.
 *
 * Each tweak saves the value it replaces, so turning the mode off puts back
 * exactly what the user had, and a reboot in the middle restores it too
 * (see {@link BootReceiver}).
 */
public final class GameMode {
    private static final String TAG = "AthenaGameMode";

    private static final String PREFS = "game_mode";
    private static final String KEY_ACTIVE = "active";
    private static final String SAVED = "saved_";

    // User choices: which tweaks the mode applies.
    public static final String OPT_DND = "opt_dnd";
    public static final String OPT_NO_HEADS_UP = "opt_no_heads_up";
    public static final String OPT_MANUAL_BRIGHTNESS = "opt_manual_brightness";
    public static final String OPT_KEEP_SCREEN_ON = "opt_keep_screen_on";

    // Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED is hidden.
    private static final String HEADS_UP = "heads_up_notifications_enabled";
    private static final int GAME_SCREEN_TIMEOUT_MS = 30 * 60 * 1000;

    private final Context mContext;
    private final ContentResolver mResolver;
    private final SharedPreferences mPrefs;

    public GameMode(Context context) {
        mContext = context.getApplicationContext();
        mResolver = mContext.getContentResolver();
        mPrefs = mContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isActive() {
        return mPrefs.getBoolean(KEY_ACTIVE, false);
    }

    public boolean isOptionEnabled(String option) {
        // Every tweak is on until the user turns it off.
        return mPrefs.getBoolean(option, true);
    }

    public void setOptionEnabled(String option, boolean enabled) {
        mPrefs.edit().putBoolean(option, enabled).apply();
    }

    public void setActive(boolean active) {
        if (active == isActive()) return;
        if (active) {
            apply();
        } else {
            restore();
        }
    }

    private void apply() {
        SharedPreferences.Editor saved = mPrefs.edit();

        if (isOptionEnabled(OPT_DND)) {
            NotificationManager nm = mContext.getSystemService(NotificationManager.class);
            if (nm.isNotificationPolicyAccessGranted()) {
                saved.putInt(SAVED + OPT_DND, nm.getCurrentInterruptionFilter());
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY);
            } else {
                Log.w(TAG, "No DND access; is config_defaultDndAccessPackages set?");
            }
        }
        if (isOptionEnabled(OPT_NO_HEADS_UP)) {
            saved.putInt(SAVED + OPT_NO_HEADS_UP, Settings.Global.getInt(mResolver, HEADS_UP, 1));
            Settings.Global.putInt(mResolver, HEADS_UP, 0);
        }
        if (isOptionEnabled(OPT_MANUAL_BRIGHTNESS)) {
            saved.putInt(SAVED + OPT_MANUAL_BRIGHTNESS, Settings.System.getInt(mResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL));
            Settings.System.putInt(mResolver, Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
        }
        if (isOptionEnabled(OPT_KEEP_SCREEN_ON)) {
            saved.putInt(SAVED + OPT_KEEP_SCREEN_ON, Settings.System.getInt(mResolver,
                    Settings.System.SCREEN_OFF_TIMEOUT, 60_000));
            Settings.System.putInt(mResolver, Settings.System.SCREEN_OFF_TIMEOUT,
                    GAME_SCREEN_TIMEOUT_MS);
        }

        saved.putBoolean(KEY_ACTIVE, true).commit();
    }

    /** Puts back every value {@link #apply()} saved. Safe to call twice. */
    public void restore() {
        SharedPreferences.Editor edit = mPrefs.edit();

        if (mPrefs.contains(SAVED + OPT_DND)) {
            NotificationManager nm = mContext.getSystemService(NotificationManager.class);
            if (nm.isNotificationPolicyAccessGranted()) {
                nm.setInterruptionFilter(mPrefs.getInt(SAVED + OPT_DND,
                        NotificationManager.INTERRUPTION_FILTER_ALL));
            }
            edit.remove(SAVED + OPT_DND);
        }
        if (mPrefs.contains(SAVED + OPT_NO_HEADS_UP)) {
            Settings.Global.putInt(mResolver, HEADS_UP,
                    mPrefs.getInt(SAVED + OPT_NO_HEADS_UP, 1));
            edit.remove(SAVED + OPT_NO_HEADS_UP);
        }
        if (mPrefs.contains(SAVED + OPT_MANUAL_BRIGHTNESS)) {
            Settings.System.putInt(mResolver, Settings.System.SCREEN_BRIGHTNESS_MODE,
                    mPrefs.getInt(SAVED + OPT_MANUAL_BRIGHTNESS,
                            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC));
            edit.remove(SAVED + OPT_MANUAL_BRIGHTNESS);
        }
        if (mPrefs.contains(SAVED + OPT_KEEP_SCREEN_ON)) {
            Settings.System.putInt(mResolver, Settings.System.SCREEN_OFF_TIMEOUT,
                    mPrefs.getInt(SAVED + OPT_KEEP_SCREEN_ON, 60_000));
            edit.remove(SAVED + OPT_KEEP_SCREEN_ON);
        }

        edit.putBoolean(KEY_ACTIVE, false).commit();
    }
}
