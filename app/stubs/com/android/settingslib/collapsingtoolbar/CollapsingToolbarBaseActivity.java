/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
// Gradle test build only: stand-in for a LineageOS-only class so the app compiles off-ROM.
package com.android.settingslib.collapsingtoolbar;

import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CollapsingToolbarBaseActivity extends AppCompatActivity {
    private TextView mTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final float d = getResources().getDisplayMetrics().density;
        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        mTitle = new TextView(this);
        mTitle.setTextSize(28);
        mTitle.setPadding((int) (20 * d), (int) (32 * d), (int) (20 * d), (int) (16 * d));
        mTitle.setText(getTitle());
        root.addView(mTitle);
        FrameLayout frame = new FrameLayout(this);
        frame.setId(R.id.content_frame);
        root.addView(frame, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    @Override
    protected void onTitleChanged(CharSequence title, int color) {
        super.onTitleChanged(title, color);
        if (mTitle != null) {
            mTitle.setText(title);
        }
    }
}
