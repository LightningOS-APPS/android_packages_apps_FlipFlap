/*
 * Copyright (c) 2017-2021 The LineageOS Project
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
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.widget.LinearLayout;

import java.util.List;

public class IceviewView extends FlipFlapView {
    private static final String TAG = "IceviewView";

    private final ClockPanel mClockPanel;
    private final LinearLayout mNotificationsView;

    public IceviewView(Context context) {
        super(context);

        inflate(context, R.layout.iceview_view, this);

        mClockPanel = findViewById(R.id.clock_panel);
        // LightningOS: no bringToFront() here; in this stacked layout it moved the clock to
        // the bottom

        mNotificationsView = findViewById(R.id.iceview_notifications);
        // LightningOS: only show the next-alarm pill when an alarm is set
        final NextAlarmPanel nextAlarm = findViewById(R.id.next_alarm_panel);
        nextAlarm.setVisibility(android.text.TextUtils.isEmpty(nextAlarm.getNextAlarm())
                ? View.GONE : View.VISIBLE);
    }

    @Override
    protected boolean supportsAlarmActions() {
        return true;
    }

    @Override
    protected void updateAlarmState(boolean active) {
        setVisibility(active ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    protected boolean supportsCallActions() {
        return true;
    }

    @Override
    protected void updateCallState(CallState callState) {
        setVisibility(callState.isActive() ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    protected boolean supportsNotifications() {
        return true;
    }

    @Override
    protected void updateNotifications(List<StatusBarNotification> notifications) {
        final List<String> packages = new java.util.ArrayList<>();
        final List<android.app.Notification> list = new java.util.ArrayList<>();
        for (StatusBarNotification sbn : notifications) {
            packages.add(sbn.getPackageName());
            list.add(sbn.getNotification());
        }
        showNotifications(packages, list);
    }

    @Override
    protected void showNotifications(List<String> packages,
            List<android.app.Notification> notifications) {
        mNotificationsView.removeAllViews();
        for (int i = 0; i < notifications.size(); i++) {
            if (FlipFlapUtils.OUR_PACKAGE_NAME.equals(packages.get(i))) {
                continue;
            }
            IceviewNotificationView inv = (IceviewNotificationView) inflate(getContext(),
                    R.layout.iceview_notification_view, null);
            inv.setNotification(notifications.get(i));
            mNotificationsView.addView(inv);
        }
    }

    private boolean shouldShowNotification(StatusBarNotification sbn) {
        return !FlipFlapUtils.OUR_PACKAGE_NAME.equals(sbn.getPackageName());
    }
}
