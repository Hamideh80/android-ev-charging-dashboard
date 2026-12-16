package com.portfolio.evcharging.ui.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;

import com.portfolio.evcharging.R;

public class CableConnectionView extends FrameLayout {

    private AppCompatImageView connectionIcon;
    private AppCompatImageView connectionStatusIcon;
    private TextView connectionStatus;

    public CableConnectionView(Context context) {
        this(context, null);
    }

    public CableConnectionView(
            Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CableConnectionView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr) {

        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        LayoutInflater.from(getContext())
                .inflate(
                        R.layout.view_cable_connection,
                        this,
                        true
                );

        connectionIcon =
                findViewById(R.id.connectionIcon);

        connectionStatusIcon =
                findViewById(R.id.connectionStatusIcon);

        connectionStatus =
                findViewById(R.id.connectionStatus);
    }

    public void bind(boolean connected) {

        int color = ContextCompat.getColor(
                getContext(),
                connected
                        ? R.color.ev_primary
                        : R.color.ev_inactive
        );

        connectionIcon.setImageResource(
                connected
                        ? R.drawable.ic_plug
                        : R.drawable.ic_unplug
        );

        connectionStatusIcon.setImageResource(
                connected
                        ? R.drawable.ic_check_circle
                        : R.drawable.ic_cancel_circle
        );

        ColorStateList tint =
                ColorStateList.valueOf(color);

        connectionIcon.setSupportImageTintList(tint);

        connectionStatusIcon.setSupportImageTintList(tint);

        connectionStatus.setText(
                connected
                        ? R.string.connected
                        : R.string.not_connected
        );
    }
}