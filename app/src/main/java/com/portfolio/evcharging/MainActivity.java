package com.portfolio.evcharging;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.portfolio.evcharging.ui.components.BatteryIndicatorView;
import com.portfolio.evcharging.ui.components.ChargeTargetProgressView;
import com.portfolio.evcharging.ui.components.MetricCardView;
import com.portfolio.evcharging.ui.components.ChargingActivityView;
import com.portfolio.evcharging.ui.components.CableConnectionView;

public class MainActivity extends AppCompatActivity {

    private BatteryIndicatorView batteryIndicator;
    private ChargeTargetProgressView chargeTargetProgress;
    private TextView chargeTargetValue;

    private MetricCardView timeCard;
    private MetricCardView powerCard;

    private ChargingActivityView chargingActivityCard;
    private CableConnectionView cableConnectionCard;

    private MaterialButton actionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        setupWindowInsets();
        initializeViews();
        renderActiveState();
    }

    private void setupWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }

    private void initializeViews() {

        batteryIndicator =
                findViewById(R.id.batteryIndicator);

        chargeTargetProgress =
                findViewById(R.id.chargeTargetProgress);

        chargeTargetValue =
                findViewById(R.id.chargeTargetValue);

        timeCard =
                findViewById(R.id.timeCard);

        powerCard =
                findViewById(R.id.powerCard);

        chargingActivityCard =
                findViewById(R.id.chargingActivityCard);

        cableConnectionCard =
                findViewById(R.id.cableConnectionCard);

        actionButton =
                findViewById(R.id.actionButton);
    }

    private void renderActiveState() {

        int batteryLevel = 62;
        int chargeTarget = 80;
        int remainingMinutes = 18;
        double chargingPower = 58.0;
        boolean cableConnected = true;

        // Battery indicators
        batteryIndicator.setBatteryLevel(batteryLevel);
        batteryIndicator.setChargeTarget(chargeTarget);

        chargeTargetProgress.setBatteryLevel(batteryLevel);
        chargeTargetProgress.setChargeTarget(chargeTarget);

        chargeTargetValue.setText(
                getString(
                        R.string.percentage_format,
                        chargeTarget
                )
        );

        // Charging activity
        chargingActivityCard.bind(
                R.drawable.ic_bolt,
                getString(R.string.charging_now),
                R.color.ev_primary
        );

        // Remaining time
        timeCard.bind(
                R.drawable.ic_clock,
                getString(R.string.time_to_target),
                getString(
                        R.string.time_remaining_format,
                        remainingMinutes
                ),
                getString(
                        R.string.target_description_format,
                        chargeTarget
                )
        );

        // Live charging power
        powerCard.bind(
                R.drawable.ic_bolt,
                getString(R.string.live_power),
                getString(
                        R.string.power_format,
                        chargingPower
                ),
                getString(R.string.dc_fast_charging)
        );

        // Physical cable connection
        cableConnectionCard.bind(cableConnected);

        // Action button
        actionButton.setText(R.string.stop_charging);
        actionButton.setEnabled(true);
    }
}