/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package lineageos.content;

public final class Intent {
    public static final String ACTION_LID_STATE_CHANGED = "lineageos.intent.action.LID_STATE_CHANGED";
    public static final String EXTRA_LID_STATE = "lineageos.intent.extra.LID_STATE";

    private Intent() {
    }
}
