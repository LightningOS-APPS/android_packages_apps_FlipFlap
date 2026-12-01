/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package lineageos.providers;

import android.content.ContentResolver;

public final class LineageSettings {
    public static final class System {
        public static final String HIGH_TOUCH_SENSITIVITY_ENABLE = "high_touch_sensitivity_enable";

        public static int getInt(ContentResolver cr, String name, int def) {
            return def;
        }

        public static boolean putInt(ContentResolver cr, String name, int value) {
            return false;
        }
    }
}
