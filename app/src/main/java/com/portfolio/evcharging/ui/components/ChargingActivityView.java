package com.portfolio.evcharging.ui.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;

import com.portfolio.evcharging.R;

public class ChargingActivityView extends FrameLayout {

    private AppCompatImageView activityIcon;
    private TextView activityStatus;

    public ChargingActivityView(Context context) {
        this(context, null);
    }

    public ChargingActivityView(
            Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ChargingActivityView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr) {

        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        LayoutInflater.from(getContext())
                .inflate(
                        R.layout.view_charging_activity,
                        this,
                        true
                );

        activityIcon = findViewById(R.id.activityIcon);
        activityStatus = findViewById(R.id.activityStatus);
    }

    public void bind(
            @DrawableRes int iconRes,
            CharSequence status,
            @ColorRes int colorRes) {

        int color = ContextCompat.getColor(
                getContext(), colorRes);

        activityIcon.setImageResource(iconRes);

        activityIcon.setSupportImageTintList(
                ColorStateList.valueOf(color));

        activityStatus.setText(status);
        activityStatus.setTextColor(color);
    }
}