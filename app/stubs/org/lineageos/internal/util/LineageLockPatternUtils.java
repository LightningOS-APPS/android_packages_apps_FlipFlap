/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package org.lineageos.internal.util;

import android.content.Context;

public class LineageLockPatternUtils {
    public LineageLockPatternUtils(Context context) {
    }

    public boolean shouldPassToSecurityView(int userId) {
        return false;
    }

    public void setPassToSecurityView(boolean enabled, int userId) {
    }
}
