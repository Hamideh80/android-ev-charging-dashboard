package com.portfolio.evcharging.ui.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.portfolio.evcharging.R;

public class ChargeTargetProgressView extends View {

    private final Paint trackPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint progressPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint markerPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF trackBounds = new RectF();
    private final RectF progressBounds = new RectF();

    private int batteryLevel = 62;
    private float displayedBatteryLevel = 62f;
    private int chargeTarget = 80;

    private float trackHeight;
    private float trackRadius;
    private float markerWidth;
    private float markerHeight;

    public ChargeTargetProgressView(Context context) {
        this(context, null);
    }

    public ChargeTargetProgressView(
            Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ChargeTargetProgressView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr) {

        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        trackHeight = getResources().getDimension(
                R.dimen.target_track_height);

        trackRadius = getResources().getDimension(
                R.dimen.target_track_radius);

        markerWidth = getResources().getDimension(
                R.dimen.target_marker_width);

        markerHeight = getResources().getDimension(
                R.dimen.target_marker_height);

        trackPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_divider));

        progressPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_primary));

        markerPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_text_primary));

        markerPaint.setStrokeWidth(markerWidth);

        setImportantForAccessibility(
                IMPORTANT_FOR_ACCESSIBILITY_YES);

        updateAccessibility();
    }

    @Override
    protected void onSizeChanged(
            int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        float left = getPaddingLeft() + markerWidth / 2f;

        float right = Math.max(left,
                w - getPaddingRight() - markerWidth / 2f);

        float centerY = getPaddingTop()
                + (h - getPaddingTop()
                - getPaddingBottom()) / 2f;

        trackBounds.set(
                left,
                centerY - trackHeight / 2f,
                right,
                centerY + trackHeight / 2f
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (trackBounds.width() <= 0) {
            return;
        }

        drawTrack(canvas);
        drawProgress(canvas);
        drawTargetMarker(canvas);
    }

    private void drawTrack(Canvas canvas) {

        canvas.drawRoundRect(
                trackBounds,
                trackRadius,
                trackRadius,
                trackPaint
        );
    }

    private void drawProgress(Canvas canvas) {

        if (displayedBatteryLevel <= 0f) {
            return;
        }

        float progressWidth =
                trackBounds.width()
                        * displayedBatteryLevel / 100f;

        progressBounds.set(
                trackBounds.left,
                trackBounds.top,
                trackBounds.left + progressWidth,
                trackBounds.bottom
        );

        canvas.drawRoundRect(
                progressBounds,
                trackRadius,
                trackRadius,
                progressPaint
        );
    }
    private void drawTargetMarker(Canvas canvas) {

        float targetX = trackBounds.left
                + trackBounds.width() * chargeTarget / 100f;

        float centerY = trackBounds.centerY();

        canvas.drawLine(
                targetX,
                centerY - markerHeight / 2f,
                targetX,
                centerY + markerHeight / 2f,
                markerPaint
        );
    }

    public void setBatteryLevel(int level) {
        setBatteryLevel(level, true);
    }

    public void setBatteryLevel(
            int level, boolean updateDisplay) {

        int validatedLevel =
                Math.max(0, Math.min(100, level));

        if (batteryLevel != validatedLevel) {

            batteryLevel = validatedLevel;
            updateAccessibility();
        }

        if (updateDisplay) {
            setDisplayedBatteryLevel(batteryLevel);
        }
    }

    public void setDisplayedBatteryLevel(float level) {

        displayedBatteryLevel =
                Math.max(0f, Math.min(100f, level));

        postInvalidateOnAnimation();
    }
    public void setChargeTarget(int target) {

        chargeTarget = Math.max(0, Math.min(100, target));

        updateAccessibility();
        invalidate();
    }

    private void updateAccessibility() {

        setContentDescription(
                getContext().getString(
                        R.string.a11y_battery_status,
                        batteryLevel,
                        chargeTarget
                )
        );
    }
}