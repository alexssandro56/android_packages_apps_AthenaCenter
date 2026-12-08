/*
 * SPDX-FileCopyrightText: The ATHENA Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.athena.center;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

/** Athena Center: ROM information, shortcuts to the ROM's features and game mode. */
public class MainActivity extends Activity {

    private GameMode mGameMode;
    private Switch mActive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mGameMode = new GameMode(this);

        ((TextView) findViewById(R.id.rom_version)).setText(RomInfo.version());
        ((TextView) findViewById(R.id.rom_build_type)).setText(RomInfo.buildType());
        ((TextView) findViewById(R.id.rom_maintainer)).setText(RomInfo.maintainer());
        ((TextView) findViewById(R.id.rom_device)).setText(RomInfo.device());
        ((TextView) findViewById(R.id.rom_android)).setText(RomInfo.android());

        bindShortcuts();

        mActive = findViewById(R.id.game_mode_active);
        mActive.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                mGameMode.setActive(on));

        bindOption(R.id.opt_dnd, GameMode.OPT_DND);
        bindOption(R.id.opt_no_heads_up, GameMode.OPT_NO_HEADS_UP);
        bindOption(R.id.opt_manual_brightness, GameMode.OPT_MANUAL_BRIGHTNESS);
        bindOption(R.id.opt_keep_screen_on, GameMode.OPT_KEEP_SCREEN_ON);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The tile may have changed it while we were in the background.
        mActive.setChecked(mGameMode.isActive());
    }

    private void bindShortcuts() {
        ViewGroup list = findViewById(R.id.features);
        LayoutInflater inflater = getLayoutInflater();
        int shown = 0;
        for (Shortcuts.Shortcut shortcut : Shortcuts.ALL) {
            Intent intent = shortcut.intent(this);
            if (intent == null) continue;
            View row = inflater.inflate(R.layout.feature_row, list, false);
            ((TextView) row.findViewById(R.id.feature_title)).setText(shortcut.title);
            ((TextView) row.findViewById(R.id.feature_summary)).setText(shortcut.summary);
            row.setOnClickListener(v -> startActivity(intent));
            list.addView(row);
            shown++;
        }
        findViewById(R.id.features_header).setVisibility(shown > 0 ? View.VISIBLE : View.GONE);
    }

    private void bindOption(int viewId, String option) {
        Switch view = findViewById(viewId);
        view.setChecked(mGameMode.isOptionEnabled(option));
        view.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                mGameMode.setOptionEnabled(option, on));
    }
}
