package com.portfolio.evcharging.ui.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.portfolio.evcharging.R;

public class BatteryIndicatorView extends View {

    private static final float START_ANGLE = -90f;
    private static final float FULL_CIRCLE = 360f;

    private final Paint trackPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint progressPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint targetPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint percentagePaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint labelPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF arcBounds = new RectF();

    private int batteryLevel = 62;
    private int chargeTarget = 80;

    private float centerX;
    private float centerY;
    private float radius;
    private float strokeWidth;
    private float markerWidth;
    private float markerLength;
    private float textGap;

    public BatteryIndicatorView(Context context) {
        this(context, null);
    }

    public BatteryIndicatorView(
            Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BatteryIndicatorView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr) {

        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        strokeWidth = getResources().getDimension(
                R.dimen.battery_ring_stroke);

        markerWidth = getResources().getDimension(
                R.dimen.battery_target_marker_width);

        markerLength = getResources().getDimension(
                R.dimen.battery_target_marker_height);

        textGap = getResources().getDimension(
                R.dimen.space_xs);

        // Background track
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(strokeWidth);
        trackPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_track));

        // Current charge progress
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(strokeWidth);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_primary));

        // Charge target marker
        targetPaint.setStyle(Paint.Style.STROKE);
        targetPaint.setStrokeWidth(markerWidth);
        targetPaint.setStrokeCap(Paint.Cap.ROUND);
        targetPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_text_primary));

        // Battery percentage
        percentagePaint.setTextAlign(Paint.Align.CENTER);
        percentagePaint.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));

        percentagePaint.setTextSize(
                getResources().getDimension(
                        R.dimen.text_battery));

        percentagePaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_text_primary));

        // Supporting label
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create(
                "sans-serif", Typeface.NORMAL));

        labelPaint.setTextSize(
                getResources().getDimension(
                        R.dimen.text_body));

        labelPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_text_secondary));

        setImportantForAccessibility(
                IMPORTANT_FOR_ACCESSIBILITY_YES);

        updateAccessibility();
    }

    @Override
    protected void onSizeChanged(
            int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        float availableWidth =
                w - getPaddingLeft() - getPaddingRight();

        float availableHeight =
                h - getPaddingTop() - getPaddingBottom();

        centerX = getPaddingLeft() + availableWidth / 2f;
        centerY = getPaddingTop() + availableHeight / 2f;

        float inset = Math.max(
                strokeWidth / 2f,
                markerLength / 2f + markerWidth / 2f);

        radius = Math.max(0,
                Math.min(availableWidth, availableHeight)
                        / 2f - inset);

        arcBounds.set(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (radius <= 0) {
            return;
        }

        drawTrack(canvas);
        drawProgress(canvas);
        drawTarget(canvas);
        drawBatteryText(canvas);
    }

    private void drawTrack(Canvas canvas) {

        canvas.drawCircle(
                centerX,
                centerY,
                radius,
                trackPaint
        );
    }

    private void drawProgress(Canvas canvas) {

        float sweepAngle =
                FULL_CIRCLE * batteryLevel / 100f;

        if (batteryLevel == 100) {
            canvas.drawCircle(
                    centerX, centerY, radius, progressPaint);
        } else if (batteryLevel > 0) {
            canvas.drawArc(
                    arcBounds,
                    START_ANGLE,
                    sweepAngle,
                    false,
                    progressPaint
            );
        }
    }

    private void drawTarget(Canvas canvas) {

        double angle = Math.toRadians(
                START_ANGLE
                        + FULL_CIRCLE * chargeTarget / 100f);

        float innerRadius = radius - markerLength / 2f;
        float outerRadius = radius + markerLength / 2f;

        float startX = centerX
                + innerRadius * (float) Math.cos(angle);

        float startY = centerY
                + innerRadius * (float) Math.sin(angle);

        float endX = centerX
                + outerRadius * (float) Math.cos(angle);

        float endY = centerY
                + outerRadius * (float) Math.sin(angle);

        canvas.drawLine(
                startX, startY,
                endX, endY,
                targetPaint
        );
    }

    private void drawBatteryText(Canvas canvas) {

        String percentage = getContext().getString(
                R.string.percentage_format, batteryLevel);

        String label = getContext().getString(
                R.string.current_charge);

        Paint.FontMetrics valueMetrics =
                percentagePaint.getFontMetrics();

        Paint.FontMetrics labelMetrics =
                labelPaint.getFontMetrics();

        float valueHeight =
                valueMetrics.descent - valueMetrics.ascent;

        float labelHeight =
                labelMetrics.descent - labelMetrics.ascent;

        float totalHeight =
                valueHeight + textGap + labelHeight;

        float top = centerY - totalHeight / 2f;

        float valueBaseline = top - valueMetrics.ascent;

        float labelBaseline = top + valueHeight
                + textGap - labelMetrics.ascent;

        canvas.drawText(
                percentage,
                centerX,
                valueBaseline,
                percentagePaint
        );

        canvas.drawText(
                label,
                centerX,
                labelBaseline,
                labelPaint
        );
    }

    public void setBatteryLevel(int level) {

        batteryLevel = Math.max(0, Math.min(100, level));

        updateAccessibility();
        invalidate();
    }

    public void setChargeTarget(int target) {

        chargeTarget = Math.max(0, Math.min(100, target));

        updateAccessibility();
        invalidate();
    }

    public int getBatteryLevel() {
        return batteryLevel;
    }

    public int getChargeTarget() {
        return chargeTarget;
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
