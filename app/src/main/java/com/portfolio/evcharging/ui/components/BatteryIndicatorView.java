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
    private static final int TEXT_FIT_ITERATIONS = 16;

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
    private float displayedBatteryLevel = 62f;
    private int chargeTarget = 80;

    private float centerX;
    private float centerY;
    private float radius;

    private float strokeWidth;
    private float markerWidth;
    private float markerLength;
    private float textGap;

    private float maxValueTextSize;
    private float maxLabelTextSize;

    private String widestValueText;
    private String labelText;

    private boolean canDrawText;

    // Constructors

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

    // Initialization

    private void init() {

        strokeWidth = getResources().getDimension(
                R.dimen.battery_ring_stroke);

        markerWidth = getResources().getDimension(
                R.dimen.battery_target_marker_width);

        markerLength = getResources().getDimension(
                R.dimen.battery_target_marker_height);

        textGap = getResources().getDimension(
                R.dimen.space_xs);

        maxValueTextSize = getResources().getDimension(
                R.dimen.text_battery);

        maxLabelTextSize = getResources().getDimension(
                R.dimen.text_body);

        configurePaints();

        widestValueText = getContext().getString(
                R.string.percentage_format, 100);

        labelText = getContext().getString(
                R.string.current_charge);

        setImportantForAccessibility(
                IMPORTANT_FOR_ACCESSIBILITY_YES);

        updateAccessibility();
    }

    private void configurePaints() {

        // Background ring
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(strokeWidth);
        trackPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_track));

        // Battery progress ring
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

        percentagePaint.setTextSize(maxValueTextSize);
        percentagePaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_text_primary));

        // Supporting label
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create(
                "sans-serif", Typeface.NORMAL));

        labelPaint.setTextSize(maxLabelTextSize);
        labelPaint.setColor(ContextCompat.getColor(
                getContext(), R.color.ev_text_secondary));
    }

    // Responsive geometry

    @Override
    protected void onSizeChanged(
            int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        updateRingGeometry(w, h);
        fitTextInsideRing();
    }

    private void updateRingGeometry(int width, int height) {

        float availableWidth = Math.max(
                0f,
                width - getPaddingLeft() - getPaddingRight());

        float availableHeight = Math.max(
                0f,
                height - getPaddingTop() - getPaddingBottom());

        centerX = getPaddingLeft() + availableWidth / 2f;
        centerY = getPaddingTop() + availableHeight / 2f;

        // Reserve space for the ring and target marker.
        float inset = Math.max(
                strokeWidth / 2f,
                markerLength / 2f + markerWidth / 2f
        );

        radius = Math.max(
                0f,
                Math.min(availableWidth, availableHeight)
                        / 2f - inset
        );

        arcBounds.set(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );
    }

    // Responsive typography

    /**
     * Finds the largest text scale that allows both lines
     * to fit inside the circular indicator.
     */
    private void fitTextInsideRing() {

        float clearRadius = radius
                - Math.max(strokeWidth, markerLength) / 2f
                - textGap;

        if (clearRadius <= textGap / 2f) {

            canDrawText = false;
            return;
        }

        float scale = 1f;

        // Binary search is only needed if the original
        // typography does not fit.
        if (!textFits(scale, clearRadius)) {

            float low = 0f;
            float high = 1f;

            for (int i = 0; i < TEXT_FIT_ITERATIONS; i++) {

                float mid = (low + high) / 2f;

                if (textFits(mid, clearRadius)) {
                    low = mid;
                } else {
                    high = mid;
                }
            }

            scale = low;
        }

        applyTextScale(scale);

        canDrawText = scale > 0f;
    }

    private void applyTextScale(float scale) {

        percentagePaint.setTextSize(
                maxValueTextSize * scale);

        labelPaint.setTextSize(
                maxLabelTextSize * scale);
    }

    /**
     * Checks whether the percentage and label fit
     * inside the ring at the requested scale.
     */
    private boolean textFits(
            float scale, float clearRadius) {

        if (clearRadius <= 0f) {
            return false;
        }

        applyTextScale(scale);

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

        float valueTop = -totalHeight / 2f;
        float valueBottom = valueTop + valueHeight;

        float labelTop = valueBottom + textGap;
        float labelBottom = labelTop + labelHeight;

        float valueHalfWidth =
                percentagePaint.measureText(widestValueText)
                        / 2f;

        float labelHalfWidth =
                labelPaint.measureText(labelText) / 2f;

        return lineFitsInCircle(
                valueHalfWidth,
                valueTop,
                valueBottom,
                clearRadius
        ) && lineFitsInCircle(
                labelHalfWidth,
                labelTop,
                labelBottom,
                clearRadius
        );
    }

    /**
     * Validates the corners of a centered text rectangle
     * against the circular boundary.
     */
    private static boolean lineFitsInCircle(
            float halfWidth,
            float top,
            float bottom,
            float circleRadius) {

        float farthestY = Math.max(
                Math.abs(top),
                Math.abs(bottom)
        );

        return halfWidth * halfWidth
                + farthestY * farthestY
                <= circleRadius * circleRadius;
    }

    // Drawing

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (radius <= 0f) {
            return;
        }

        drawTrack(canvas);
        drawProgress(canvas);
        drawTarget(canvas);

        if (canDrawText) {
            drawBatteryText(canvas);
        }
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

        if (displayedBatteryLevel <= 0f) {
            return;
        }

        if (displayedBatteryLevel >= 100f) {

            canvas.drawCircle(
                    centerX,
                    centerY,
                    radius,
                    progressPaint
            );

            return;
        }

        float sweepAngle =
                FULL_CIRCLE * displayedBatteryLevel / 100f;

        canvas.drawArc(
                arcBounds,
                START_ANGLE,
                sweepAngle,
                false,
                progressPaint
        );
    }

    private void drawTarget(Canvas canvas) {

        double angle = Math.toRadians(
                START_ANGLE
                        + FULL_CIRCLE * chargeTarget / 100f
        );

        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);

        float innerRadius = Math.max(
                0f,
                radius - markerLength / 2f
        );

        float outerRadius =
                radius + markerLength / 2f;

        float startX = centerX + innerRadius * cos;
        float startY = centerY + innerRadius * sin;

        float endX = centerX + outerRadius * cos;
        float endY = centerY + outerRadius * sin;

        canvas.drawLine(
                startX,
                startY,
                endX,
                endY,
                targetPaint
        );
    }

    private void drawBatteryText(Canvas canvas) {

        String percentage = getContext().getString(
                R.string.percentage_format,
                Math.round(displayedBatteryLevel)
        );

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

        float valueBaseline =
                top - valueMetrics.ascent;

        float labelBaseline =
                top + valueHeight
                        + textGap - labelMetrics.ascent;

        canvas.drawText(
                percentage,
                centerX,
                valueBaseline,
                percentagePaint
        );

        canvas.drawText(
                labelText,
                centerX,
                labelBaseline,
                labelPaint
        );
    }

    // Public API

    public void setBatteryLevel(int level) {
        setBatteryLevel(level, true);
    }

    public void setBatteryLevel(
            int level, boolean updateDisplay) {

        int validatedLevel = clampPercentage(level);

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

    public float getDisplayedBatteryLevel() {
        return displayedBatteryLevel;
    }

    public void setChargeTarget(int target) {

        int validatedTarget = clampPercentage(target);

        if (chargeTarget == validatedTarget) {
            return;
        }

        chargeTarget = validatedTarget;

        updateAccessibility();
        invalidate();
    }

    public int getBatteryLevel() {
        return batteryLevel;
    }

    public int getChargeTarget() {
        return chargeTarget;
    }

    private static int clampPercentage(int value) {
        return Math.max(0, Math.min(100, value));
    }

    // Accessibility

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