/*
 * SPDX-FileCopyrightText: The ATHENA Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.athena.center;

import android.os.Build;
import android.os.SystemProperties;

/** Reads the ro.athena.* properties set by vendor/athena/config/version.mk. */
public final class RomInfo {
    private RomInfo() {}

    public static String version() {
        return SystemProperties.get("ro.athena.display.version", "?");
    }

    public static String buildType() {
        return SystemProperties.get("ro.athena.build.type", "UNOFFICIAL");
    }

    public static String maintainer() {
        return SystemProperties.get("ro.athena.maintainer", "-");
    }

    public static String device() {
        return Build.MODEL + " (" + Build.DEVICE + ")";
    }

    public static String android() {
        return Build.VERSION.RELEASE + " · " + Build.VERSION.SECURITY_PATCH;
    }
}
