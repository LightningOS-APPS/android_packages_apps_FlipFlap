/*
 * Copyright (c) 2017 The LineageOS Project
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 * Also add information on how to contact you by electronic and paper mail.
 *
 */

package org.lineageos.flipflap;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;

public class PhonePanel extends RelativeLayout {
    private static final String TAG = "AlarmPanel";

    public PhonePanel(Context context) {
        this(context, null);
    }

    public PhonePanel(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PhonePanel(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * LightningOS: while ringing, Answer and Decline sit side by side in the middle; during
     * a call only End call shows, so centre it.
     */
    public void layoutButtons(boolean ringing) {
        final View ignore = findViewById(R.id.ignore_button);
        if (ignore == null) {
            return;
        }
        final RelativeLayout.LayoutParams lp =
                (RelativeLayout.LayoutParams) ignore.getLayoutParams();
        if (ringing) {
            lp.removeRule(RelativeLayout.CENTER_HORIZONTAL);
            lp.addRule(RelativeLayout.END_OF, R.id.phone_center);
            lp.setMarginStart((int) (6 * getResources().getDisplayMetrics().density));
        } else {
            lp.removeRule(RelativeLayout.END_OF);
            lp.addRule(RelativeLayout.CENTER_HORIZONTAL);
            lp.setMarginStart(0);
        }
        ignore.setLayoutParams(lp);
    }
}
