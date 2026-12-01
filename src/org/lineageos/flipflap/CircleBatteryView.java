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

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.os.BatteryManager;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

public class CircleBatteryView extends View {
    private static final String TAG = "CircleBatteryView";

    private final Context mContext;
    private final Resources mResources;
    private final Paint mPaint;
    // LightningOS: battery ring and percentage
    private final Paint mTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.RectF mArcRect = new android.graphics.RectF();
    private int mLevel = -1;
    private boolean mCharging;
    private float mCenterX;
    private float mCenterY;
    private float mRadius;

    private boolean mBatteryStateReceiverRegistered;
    private final BroadcastReceiver mBatteryStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL;

            // LightningOS: keep the level and pick the ring colour
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            mLevel = (level < 0 || scale <= 0) ? -1 : level * 100 / scale;
            mCharging = isCharging;
            if (isCharging) {
                mArcPaint.setColor(mContext.getColor(R.color.cover_answer));
            } else if (mLevel >= 0 && mLevel < 15) {
                mArcPaint.setColor(mContext.getColor(R.color.cover_alert));
            } else {
                mArcPaint.setColor(mContext.getColor(R.color.cover_primary));
            }
            postInvalidate();
        }
    };

    public CircleBatteryView(Context context) {
        this(context, null);
    }

    public CircleBatteryView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CircleBatteryView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        mContext = context;

        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Style.FILL);
        mResources = mContext.getResources();
        mPaint.setColor(context.getColor(R.color.cover_container));
        final float ring = mResources.getDimension(R.dimen.cover_ring_width);
        mTrackPaint.setStyle(Style.STROKE);
        mTrackPaint.setStrokeWidth(ring);
        mTrackPaint.setColor(context.getColor(R.color.cover_container_high));
        mArcPaint.setStyle(Style.STROKE);
        mArcPaint.setStrokeWidth(ring);
        mArcPaint.setStrokeCap(Paint.Cap.ROUND);
        mArcPaint.setStrokeJoin(Paint.Join.ROUND);
        mArcPaint.setColor(context.getColor(R.color.cover_primary));
        mTextPaint.setColor(context.getColor(R.color.cover_primary));
        mTextPaint.setTextAlign(Paint.Align.CENTER);
        mTextPaint.setTextSize(13 * mResources.getDisplayMetrics().scaledDensity);
        mTextPaint.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.NORMAL));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!mBatteryStateReceiverRegistered) {
            mContext.registerReceiver(mBatteryStateReceiver,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                    ContextCompat.RECEIVER_EXPORTED);
            mBatteryStateReceiverRegistered = true;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (mBatteryStateReceiverRegistered) {
            mContext.unregisterReceiver(mBatteryStateReceiver);
            mBatteryStateReceiverRegistered = false;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mCenterX = 0.5F * w;
        mCenterY = 13.0F * h / 48.0F;
        mRadius = 4.0F * w / 9.0F + mResources.getDimensionPixelSize(R.dimen.radius_offset);
    }

    @Override
    public void onDraw(Canvas canvas) {
        canvas.drawRGB(0, 0, 0);
        // LightningOS: a wavy Material 3 "cookie" disc with the battery traced round its edge
        // and the percentage on top. The cookie stays inside the cover's round window.
        final float inset = mTrackPaint.getStrokeWidth() / 2f + 2f;
        buildCookie(mCookie, mRadius, 0f);
        canvas.drawPath(mCookie, mPaint);
        buildCookie(mRing, mRadius - inset, inset);
        canvas.drawPath(mRing, mTrackPaint);
        if (mLevel >= 0 && FlipFlapUtils.showBatteryStatus(mContext)) {
            mMeasure.setPath(mRing, false);
            mArc.reset();
            mMeasure.getSegment(0f, mMeasure.getLength() * mLevel / 100f, mArc, true);
            canvas.drawPath(mArc, mArcPaint);
            mTextPaint.setColor(mArcPaint.getColor());
            canvas.drawText((mCharging ? "\u26A1 " : "") + mLevel + "%", mCenterX,
                    mCenterY - mRadius + mTrackPaint.getStrokeWidth() + 30
                            * mResources.getDisplayMetrics().density, mTextPaint);
        }
    }

    private static final int LOBES = 12;
    private static final float DEPTH = 0.035f;
    private final android.graphics.Path mCookie = new android.graphics.Path();
    private final android.graphics.Path mRing = new android.graphics.Path();
    private final android.graphics.Path mArc = new android.graphics.Path();
    private final android.graphics.PathMeasure mMeasure = new android.graphics.PathMeasure();

    /** Cookie outline whose bumps reach {@code outer}, starting at the top, clockwise. */
    private void buildCookie(android.graphics.Path path, float outer, float unused) {
        path.reset();
        final float base = outer / (1f + DEPTH);
        final int steps = 240;
        for (int i = 0; i <= steps; i++) {
            final double t = -Math.PI / 2 + 2 * Math.PI * i / steps;
            final double r = base * (1 + DEPTH * Math.cos(LOBES * (t + Math.PI / 2)));
            final float x = (float) (mCenterX + r * Math.cos(t));
            final float y = (float) (mCenterY + r * Math.sin(t));
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
    }
}
