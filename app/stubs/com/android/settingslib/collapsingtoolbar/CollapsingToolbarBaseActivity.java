/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package com.android.settingslib.collapsingtoolbar;

import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

public class CollapsingToolbarBaseActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout frame = new FrameLayout(this);
        frame.setId(R.id.content_frame);
        frame.setFitsSystemWindows(true);
        setContentView(frame);
    }
}
