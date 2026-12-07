/*
 * SPDX-FileCopyrightText: The ATHENA Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.athena.center;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Modo Jogo does not survive a reboot: if the phone restarted while it was
 * on, put the user's settings back.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(intent.getAction())) return;
        GameMode mode = new GameMode(context);
        if (mode.isActive()) {
            mode.restore();
        }
    }
}
