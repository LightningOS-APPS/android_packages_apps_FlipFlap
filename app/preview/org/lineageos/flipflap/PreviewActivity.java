/*
 * SPDX-FileCopyrightText: LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.flipflap;

import android.app.Notification;
import android.app.NotificationChannel;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Process;
import android.os.UserHandle;
import android.service.notification.StatusBarNotification;
import android.telephony.TelephonyManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * LightningOS (Gradle test build only): shows each flip-cover screen on any phone.
 *
 * Pick a cover style at the top. The cover screen fills the middle, with the parts a real
 * cover would hide darkened. The buttons at the bottom fake an incoming call, an alarm and
 * notifications, so every state can be tried without a cover or a LineageOS ROM.
 */
public class PreviewActivity extends AppCompatActivity {

    private static final String[] STYLE_NAMES = { "Circle", "Window", "Dots", "Full" };
    private static final int[] STYLES = {
            FlipFlapUtils.COVER_STYLE_CIRCLE, FlipFlapUtils.COVER_STYLE_RECTANGULAR,
            FlipFlapUtils.COVER_STYLE_DOTCASE, FlipFlapUtils.COVER_STYLE_ICEVIEW
    };

    private FrameLayout mCoverFrame;
    private CoverMask mMask;
    private FlipFlapView mCover;
    private int mStyle = FlipFlapUtils.COVER_STYLE_CIRCLE;
    private final List<Button> mStyleButtons = new ArrayList<>();
    private boolean mRinging;
    private boolean mAlarm;
    private boolean mNotified;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        FlipFlapUtils.sPreview = true;
        CrashActivity.install(this);
        super.onCreate(savedInstanceState);

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.setBackgroundColor(Color.rgb(18, 18, 22));

        final TextView title = new TextView(this);
        title.setText("FlipFlap preview");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setPadding(dp(20), dp(12), dp(20), dp(4));
        root.addView(title);

        final LinearLayout styles = new LinearLayout(this);
        styles.setPadding(dp(12), 0, dp(12), dp(8));
        for (int i = 0; i < STYLES.length; i++) {
            final int style = STYLES[i];
            final Button b = button(STYLE_NAMES[i]);
            b.setOnClickListener(v -> showStyle(style));
            mStyleButtons.add(b);
            styles.addView(b);
        }
        root.addView(scroll(styles));

        mCoverFrame = new FrameLayout(this);
        mCoverFrame.setBackgroundColor(Color.BLACK);
        root.addView(mCoverFrame, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        mMask = new CoverMask(this);

        final LinearLayout actions = new LinearLayout(this);
        actions.setPadding(dp(12), dp(8), dp(12), dp(8));
        final Button ring = button("Ring");
        ring.setOnClickListener(v -> toggleCall());
        actions.addView(ring);
        final Button alarm = button("Alarm");
        alarm.setOnClickListener(v -> toggleAlarm());
        actions.addView(alarm);
        final Button notify = button("Notify");
        notify.setOnClickListener(v -> toggleNotifications());
        actions.addView(notify);
        final Button settings = button("Settings");
        settings.setOnClickListener(
                v -> startActivity(new Intent(this, FlipFlapSettingsActivity.class)));
        actions.addView(settings);
        root.addView(scroll(actions));

        setContentView(root);
        showStyle(mStyle);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private Button button(String text) {
        final Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    private View scroll(View content) {
        final HorizontalScrollView s = new HorizontalScrollView(this);
        s.setHorizontalScrollBarEnabled(false);
        s.addView(content);
        return s;
    }

    private void showStyle(int style) {
        mStyle = style;
        for (int i = 0; i < STYLES.length; i++) {
            mStyleButtons.get(i).setAlpha(STYLES[i] == style ? 1f : 0.55f);
        }
        mCoverFrame.removeAllViews();
        switch (style) {
            case FlipFlapUtils.COVER_STYLE_DOTCASE:
                mCover = new DotcaseView(this);
                break;
            case FlipFlapUtils.COVER_STYLE_RECTANGULAR:
                mCover = new RectangularView(this);
                break;
            case FlipFlapUtils.COVER_STYLE_ICEVIEW:
                mCover = new IceviewView(this);
                break;
            default:
                mCover = new CircleView(this);
                break;
        }
        mCoverFrame.addView(mCover, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        mMask.setStyle(style);
        mCoverFrame.addView(mMask, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        mRinging = false;
        mAlarm = false;
        mNotified = false;
        mCover.post(() -> mCover.updateCallState(
                new CallState(this, TelephonyManager.CALL_STATE_IDLE, null)));
    }

    private void toggleCall() {
        mRinging = !mRinging;
        mCover.updateCallState(new CallState(this, mRinging
                ? TelephonyManager.CALL_STATE_RINGING : TelephonyManager.CALL_STATE_IDLE,
                mRinging ? "+44 7700 900123" : null));
    }

    private void toggleAlarm() {
        mAlarm = !mAlarm;
        mCover.updateAlarmState(mAlarm);
    }

    private void toggleNotifications() {
        mNotified = !mNotified;
        final List<StatusBarNotification> list = new ArrayList<>();
        if (mNotified) {
            list.add(fake("com.google.android.gm", "Sam", "Lunch tomorrow?"));
            list.add(fake("com.whatsapp", "Family", "Photos from the weekend"));
            list.add(fake("com.android.email", "Delivery", "Your parcel arrives today"));
        }
        mCover.updateNotifications(list);
    }

    @SuppressWarnings("deprecation")
    private StatusBarNotification fake(String pkg, String title, String text) {
        final Notification n = new Notification.Builder(this, "preview")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(Notification.PRIORITY_HIGH)
                .build();
        return new StatusBarNotification(pkg, pkg, title.hashCode(), null, Process.myUid(), 0,
                n, Process.myUserHandle(), null, System.currentTimeMillis());
    }

    @Override
    protected void onDestroy() {
        mCoverFrame.removeAllViews();
        super.onDestroy();
    }

    /** Darkens what a real cover would hide, leaving its window clear. */
    private static final class CoverMask extends View {
        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mPath = new Path();
        private final RectF mRect = new RectF();
        private int mStyle;

        CoverMask(Context context) {
            super(context);
            mPaint.setColor(Color.argb(215, 22, 22, 28));
            setClickable(false);
        }

        void setStyle(int style) {
            mStyle = style;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final float w = getWidth();
            final float h = getHeight();
            mPath.reset();
            mPath.setFillType(Path.FillType.EVEN_ODD);
            mPath.addRect(0, 0, w, h, Path.Direction.CW);
            if (mStyle == FlipFlapUtils.COVER_STYLE_CIRCLE) {
                // same circle CircleBatteryView draws
                final float r = 4f * w / 9f
                        + getResources().getDimensionPixelSize(R.dimen.radius_offset);
                mPath.addCircle(w / 2f, 13f * h / 48f
                        + getResources().getDimensionPixelSize(R.dimen.y_offset), r,
                        Path.Direction.CW);
            } else if (mStyle == FlipFlapUtils.COVER_STYLE_RECTANGULAR) {
                final float left = getResources().getDimensionPixelSize(
                        R.dimen.rectangular_window_left);
                final float top = getResources().getDimensionPixelSize(
                        R.dimen.rectangular_window_top);
                mRect.set(left, top,
                        left + getResources().getDimensionPixelSize(
                                R.dimen.rectangular_window_width),
                        top + getResources().getDimensionPixelSize(
                                R.dimen.rectangular_window_height));
                mPath.addRoundRect(mRect, 24, 24, Path.Direction.CW);
            } else {
                return; // dot case and full-screen covers show the whole screen
            }
            canvas.drawPath(mPath, mPaint);
        }
    }
}
