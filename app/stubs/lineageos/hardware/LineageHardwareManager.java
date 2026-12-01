/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package lineageos.hardware;

import android.content.Context;

public final class LineageHardwareManager {
    public static final int FEATURE_HIGH_TOUCH_SENSITIVITY = 0x10;

    private static final LineageHardwareManager INSTANCE = new LineageHardwareManager();

    public static LineageHardwareManager getInstance(Context context) {
        return INSTANCE;
    }

    public boolean isSupported(int feature) {
        return false;
    }
}
