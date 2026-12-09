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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/** ATHENA Hub: ROM information, shortcuts to the ROM's features and game mode. */
public class MainActivity extends Activity {

    /** Feature tiles take these ring colors in turn: green, yellow, light blue. */
    private static final int[] TILE_RINGS = {
        R.drawable.bg_icon_ring_green, R.drawable.bg_icon_ring_yellow, R.drawable.bg_icon_ring_blue,
    };
    private static final int[] TILE_TINTS = {
        R.color.athena_accent_green, R.color.athena_accent_yellow, R.color.athena_accent_blue,
    };

    private GameMode mGameMode;
    private Switch mActive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mGameMode = new GameMode(this);

        View back = findViewById(R.id.back);
        if (back != null) back.setOnClickListener(v -> finish());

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

    /** Lays the installed features out as a two-column grid of tiles. */
    private void bindShortcuts() {
        ViewGroup list = findViewById(R.id.features);
        LayoutInflater inflater = getLayoutInflater();
        int gap = getResources().getDimensionPixelSize(R.dimen.athena_grid_gap);
        LinearLayout row = null;
        int shown = 0;
        for (Shortcuts.Shortcut shortcut : Shortcuts.ALL) {
            Intent intent = shortcut.intent(this);
            if (intent == null) continue;
            if (shown % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (shown > 0) rowParams.topMargin = gap;
                list.addView(row, rowParams);
            }
            View tile = inflater.inflate(R.layout.feature_tile, row, false);
            ((TextView) tile.findViewById(R.id.feature_title)).setText(shortcut.title);
            ((TextView) tile.findViewById(R.id.feature_summary)).setText(shortcut.summary);
            ImageView icon = tile.findViewById(R.id.feature_icon);
            int accent = shown % TILE_RINGS.length;
            icon.setImageResource(shortcut.icon);
            icon.setBackgroundResource(TILE_RINGS[accent]);
            icon.setImageTintList(getColorStateList(TILE_TINTS[accent]));
            tile.setOnClickListener(v -> startActivity(intent));
            row.addView(tile, tileParams(shown % 2 == 1 ? gap : 0));
            shown++;
        }
        if (shown % 2 == 1 && row != null) {
            // Keep the last tile half wide.
            row.addView(new View(this), tileParams(gap));
        }
        findViewById(R.id.features_header).setVisibility(shown > 0 ? View.VISIBLE : View.GONE);
    }

    private static LinearLayout.LayoutParams tileParams(int marginStart) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        params.setMarginStart(marginStart);
        return params;
    }

    private void bindOption(int viewId, String option) {
        Switch view = findViewById(viewId);
        view.setChecked(mGameMode.isOptionEnabled(option));
        view.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                mGameMode.setOptionEnabled(option, on));
    }
}
