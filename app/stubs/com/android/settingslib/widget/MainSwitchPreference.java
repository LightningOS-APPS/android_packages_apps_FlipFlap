/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package com.android.settingslib.widget;

import android.content.Context;
import android.util.AttributeSet;

import androidx.preference.SwitchPreferenceCompat;

public class MainSwitchPreference extends SwitchPreferenceCompat {
    public MainSwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MainSwitchPreference(Context context) {
        super(context);
    }
}
