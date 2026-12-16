package com.portfolio.evcharging.ui.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.portfolio.evcharging.R;

public class MetricCardView extends FrameLayout {

    private ImageView metricIcon;
    private TextView metricLabel;
    private TextView metricValue;
    private TextView metricDescription;

    public MetricCardView(Context context) {
        this(context, null);
    }

    public MetricCardView(
            Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MetricCardView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr) {

        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        LayoutInflater.from(getContext())
                .inflate(R.layout.view_metric_card, this, true);

        metricIcon = findViewById(R.id.metricIcon);
        metricLabel = findViewById(R.id.metricLabel);
        metricValue = findViewById(R.id.metricValue);
        metricDescription = findViewById(R.id.metricDescription);
    }

    public void setIcon(@DrawableRes int iconRes) {
        metricIcon.setImageResource(iconRes);
    }

    public void setLabel(CharSequence label) {
        metricLabel.setText(label);
    }

    public void setValue(CharSequence value) {
        metricValue.setText(value);
    }

    public void setDescription(CharSequence description) {

        metricDescription.setText(description);

        metricDescription.setVisibility(
                description == null || description.length() == 0
                        ? INVISIBLE
                        : VISIBLE
        );
    }

    public void bind(
            @DrawableRes int iconRes,
            CharSequence label,
            CharSequence value,
            CharSequence description) {

        setIcon(iconRes);
        setLabel(label);
        setValue(value);
        setDescription(description);
    }
}