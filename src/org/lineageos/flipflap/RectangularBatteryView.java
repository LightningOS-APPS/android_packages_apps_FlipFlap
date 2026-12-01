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
import android.graphics.Rect;
import android.os.BatteryManager;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

public class RectangularBatteryView extends View {
    private static final String TAG = "RectangularBatteryView";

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
    private Rect mRect;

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

    public RectangularBatteryView(Context context) {
        this(context, null);
    }

    public RectangularBatteryView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RectangularBatteryView(Context context, AttributeSet attrs, int defStyleAttr) {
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
        int width = mResources.getDimensionPixelSize(R.dimen.rectangular_window_width);
        int height = mResources.getDimensionPixelSize(R.dimen.rectangular_window_height);
        mRect = new Rect(0, 0, width, height);
    }

    @Override
    public void onDraw(Canvas canvas) {
        canvas.drawRGB(0, 0, 0);
        // LightningOS: rounded dark window with a battery bar along the bottom and the
        // percentage in the top corner
        final float d = mResources.getDisplayMetrics().density;
        mArcRect.set(mRect);
        canvas.drawRoundRect(mArcRect, 24 * d, 24 * d, mPaint);
        if (mLevel >= 0 && FlipFlapUtils.showBatteryStatus(mContext)) {
            final float bar = mTrackPaint.getStrokeWidth();
            final float y = mRect.bottom - 14 * d;
            final float left = mRect.left + 24 * d;
            final float right = mRect.right - 24 * d;
            mTrackPaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(left, y, right, y, mTrackPaint);
            canvas.drawLine(left, y, left + (right - left) * mLevel / 100f, y, mArcPaint);
            mTextPaint.setColor(mArcPaint.getColor());
            mTextPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText((mCharging ? "\u26A1 " : "") + mLevel + "%", right,
                    mRect.top + 26 * d, mTextPaint);
        }
    }
}
