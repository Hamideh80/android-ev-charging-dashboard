package com.portfolio.evcharging;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;

import com.portfolio.evcharging.model.ChargingState;
import com.portfolio.evcharging.model.ChargingStatus;
import com.portfolio.evcharging.viewmodel.ChargingViewModel;

import com.portfolio.evcharging.ui.components.BatteryIndicatorView;
import com.portfolio.evcharging.ui.components.ChargeTargetProgressView;
import com.portfolio.evcharging.ui.components.MetricCardView;
import com.portfolio.evcharging.ui.components.ChargingActivityView;
import com.portfolio.evcharging.ui.components.CableConnectionView;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.View;
import androidx.appcompat.widget.PopupMenu;

public class MainActivity extends AppCompatActivity {

    private ChargingViewModel viewModel;

    private BatteryIndicatorView batteryIndicator;
    private ChargeTargetProgressView chargeTargetProgress;
    private TextView chargeTargetValue;
    private static final long BATTERY_ANIMATION_DURATION = 650L;

    private ValueAnimator batteryAnimator;
    private boolean hasRenderedBattery;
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
        initializeViewModel();
        setupListeners();
        observeState();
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

    private void initializeViewModel() {

        viewModel = new ViewModelProvider(this)
                .get(ChargingViewModel.class);
    }

    private void setupListeners() {

        actionButton.setOnClickListener(
                v -> viewModel.onActionButtonClicked()
        );

        MaterialButton demoStatesButton =
                findViewById(R.id.demoStatesButton);

        demoStatesButton.setOnClickListener(
                this::showScenarioMenu
        );
    }

    private void showScenarioMenu(View anchor) {

        PopupMenu popupMenu = new PopupMenu(this, anchor);

        popupMenu.getMenuInflater().inflate(
                R.menu.menu_charging_scenarios,
                popupMenu.getMenu()
        );

        popupMenu.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            if (id == R.id.scenarioActive) {

                viewModel.loadActiveScenario();

            } else if (id == R.id.scenarioCompleted) {

                viewModel.loadCompletedScenario();

            } else if (id == R.id.scenarioScheduled) {

                viewModel.loadScheduledScenario();

            } else if (id == R.id.scenarioDisconnected) {

                viewModel.loadDisconnectedScenario();

            } else if (id == R.id.scenarioError) {

                viewModel.loadErrorScenario();

            } else {

                return false;
            }

            return true;
        });

        popupMenu.show();
    }

    private void observeState() {

        viewModel.getChargingState()
                .observe(this, this::render);
    }

    private void render(ChargingState state) {

        if (state == null) {
            return;
        }

        renderBattery(state);
        renderChargingActivity(state);
        renderTimeToTarget(state);
        renderLivePower(state);
        renderCableConnection(state);
        renderActionButton(state);
    }

    private void renderBattery(ChargingState state) {

        int batteryLevel = state.getBatteryLevel();
        int target = state.getChargeTarget();

        int previousLevel = batteryIndicator.getBatteryLevel();

        batteryIndicator.setChargeTarget(target);
        chargeTargetProgress.setChargeTarget(target);

        chargeTargetValue.setText(
                getString(R.string.percentage_format, target)
        );

        // Render the first state immediately.
        // Also respect the system animation settings.
        if (!hasRenderedBattery
                || !ValueAnimator.areAnimatorsEnabled()) {

            cancelBatteryAnimation();

            batteryIndicator.setBatteryLevel(batteryLevel);
            chargeTargetProgress.setBatteryLevel(batteryLevel);

            hasRenderedBattery = true;
            return;
        }

        // Do not restart the animation if the battery
        // percentage has not changed.
        if (previousLevel == batteryLevel) {
            return;
        }

        animateBatteryLevel(batteryLevel);
    }

    private void animateBatteryLevel(int newLevel) {

        cancelBatteryAnimation();

        // Continue from the currently displayed position.
        float startLevel =
                batteryIndicator.getDisplayedBatteryLevel();

        // Update actual data without jumping visually.
        batteryIndicator.setBatteryLevel(newLevel, false);
        chargeTargetProgress.setBatteryLevel(newLevel, false);

        batteryAnimator = ValueAnimator.ofFloat(
                startLevel,
                newLevel
        );

        batteryAnimator.setDuration(
                BATTERY_ANIMATION_DURATION);

        batteryAnimator.setInterpolator(
                new AccelerateDecelerateInterpolator());

        batteryAnimator.addUpdateListener(animation -> {

            float animatedLevel =
                    (float) animation.getAnimatedValue();

            batteryIndicator.setDisplayedBatteryLevel(
                    animatedLevel);

            chargeTargetProgress.setDisplayedBatteryLevel(
                    animatedLevel);
        });

        batteryAnimator.start();
    }

    private void cancelBatteryAnimation() {

        if (batteryAnimator != null) {

            batteryAnimator.cancel();
            batteryAnimator = null;
        }
    }

    @Override
    protected void onDestroy() {

        cancelBatteryAnimation();

        super.onDestroy();
    }
    private void renderChargingActivity(ChargingState state) {

        switch (state.getStatus()) {

            case ACTIVE:
                chargingActivityCard.bind(
                        R.drawable.ic_bolt,
                        getString(R.string.charging_now),
                        R.color.ev_primary
                );
                break;

            case COMPLETED:
                chargingActivityCard.bind(
                        R.drawable.ic_check_circle,
                        getString(R.string.charging_complete),
                        R.color.ev_primary
                );
                break;

            case SCHEDULED:

                String scheduledTime =
                        state.getScheduledStartTime();

                chargingActivityCard.bind(
                        R.drawable.ic_clock,
                        getString(
                                R.string.charging_scheduled,
                                scheduledTime != null
                                        ? scheduledTime
                                        : getString(R.string.unavailable)
                        ),
                        R.color.ev_text_secondary
                );
                break;

            case NOT_CHARGING:
                chargingActivityCard.bind(
                        state.isCableConnected()
                                ? R.drawable.ic_pause_circle
                                : R.drawable.ic_unplug,
                        getString(R.string.not_charging),
                        R.color.ev_inactive
                );
                break;

            case ERROR:
                chargingActivityCard.bind(
                        R.drawable.ic_warning,
                        getString(R.string.charging_interrupted),
                        R.color.ev_error
                );
                break;
        }
    }

    private void renderTimeToTarget(ChargingState state) {

        String value;
        String description = null;

        Integer remainingMinutes =
                state.getRemainingMinutes();

        if (state.getStatus() == ChargingStatus.COMPLETED) {

            value = getString(R.string.target_reached);

        } else if (remainingMinutes != null) {

            value = getString(
                    R.string.time_remaining_format,
                    remainingMinutes
            );

            description = getString(
                    R.string.target_description_format,
                    state.getChargeTarget()
            );

        } else if (state.getStatus() == ChargingStatus.ERROR
                || state.getStatus() == ChargingStatus.ACTIVE) {

            value = getString(R.string.unavailable);

        } else {

            value = getString(R.string.not_applicable);
        }

        timeCard.bind(
                R.drawable.ic_clock,
                getString(R.string.time_to_target),
                value,
                description
        );
    }

    private void renderLivePower(ChargingState state) {

        Double chargingPower = state.getChargingPower();

        String value = chargingPower == null
                ? getString(R.string.unavailable)
                : getString(
                R.string.power_format,
                chargingPower
        );

        String description =
                state.getStatus() == ChargingStatus.ACTIVE
                        && chargingPower != null
                        ? getString(R.string.dc_fast_charging)
                        : null;

        powerCard.bind(
                R.drawable.ic_bolt,
                getString(R.string.live_power),
                value,
                description
        );
    }

    private void renderCableConnection(ChargingState state) {

        cableConnectionCard.bind(
                state.isCableConnected()
        );
    }

    private void renderActionButton(ChargingState state) {

        boolean enabled =
                state.isParked()
                        && state.isCableConnected();

        switch (state.getStatus()) {

            case ACTIVE:
                actionButton.setText(R.string.stop_charging);
                break;

            case COMPLETED:
                actionButton.setText(R.string.done);

                // No navigation destination in this prototype.
                enabled = false;
                break;

            case SCHEDULED:
            case NOT_CHARGING:
                actionButton.setText(R.string.charge_now);
                enabled = enabled
                        && state.getBatteryLevel()
                        < state.getChargeTarget();
                break;

            case ERROR:
                actionButton.setText(R.string.retry);
                enabled = enabled
                        && state.getBatteryLevel()
                        < state.getChargeTarget();
                break;
        }

        actionButton.setEnabled(enabled);
    }
}