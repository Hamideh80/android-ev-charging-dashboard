package com.portfolio.evcharging.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.portfolio.evcharging.model.ChargingState;
import com.portfolio.evcharging.model.ChargingStatus;

public class ChargingViewModel extends ViewModel {

    private final MutableLiveData<ChargingState> chargingState =
            new MutableLiveData<>();

    public ChargingViewModel() {
        loadActiveScenario();
    }

    public LiveData<ChargingState> getChargingState() {
        return chargingState;
    }

    // -----------------------------------------
    // Mock charging scenarios
    // -----------------------------------------

    public void loadActiveScenario() {

        chargingState.setValue(new ChargingState(
                62,
                80,
                true,
                true,
                ChargingStatus.ACTIVE,
                18,
                58.0,
                null
        ));
    }

    public void loadCompletedScenario() {

        chargingState.setValue(new ChargingState(
                80,
                80,
                true,
                true,
                ChargingStatus.COMPLETED,
                0,
                0.0,
                null
        ));
    }

    public void loadScheduledScenario() {

        chargingState.setValue(new ChargingState(
                45,
                80,
                true,
                true,
                ChargingStatus.SCHEDULED,
                null,
                0.0,
                "11:00 PM"
        ));
    }

    public void loadDisconnectedScenario() {

        chargingState.setValue(new ChargingState(
                45,
                80,
                false,
                true,
                ChargingStatus.NOT_CHARGING,
                null,
                0.0,
                null
        ));
    }

    public void loadErrorScenario() {

        chargingState.setValue(new ChargingState(
                62,
                80,
                true,
                true,
                ChargingStatus.ERROR,
                null,
                null,
                null
        ));
    }

    // -----------------------------------------
    // User actions
    // -----------------------------------------

    public void onActionButtonClicked() {

        ChargingState currentState =
                chargingState.getValue();

        if (currentState == null
                || !currentState.isParked()
                || !currentState.isCableConnected()) {
            return;
        }

        switch (currentState.getStatus()) {

            case ACTIVE:
                stopCharging(currentState);
                break;

            case SCHEDULED:
            case NOT_CHARGING:
            case ERROR:
                startCharging(currentState);
                break;

            case COMPLETED:
                // No navigation destination in this prototype.
                break;
        }
    }

    private void stopCharging(ChargingState currentState) {

        chargingState.setValue(new ChargingState(
                currentState.getBatteryLevel(),
                currentState.getChargeTarget(),
                currentState.isCableConnected(),
                currentState.isParked(),
                ChargingStatus.NOT_CHARGING,
                null,
                0.0,
                null
        ));
    }

    private void startCharging(ChargingState currentState) {

        int batteryLevel = currentState.getBatteryLevel();
        int target = currentState.getChargeTarget();

        if (batteryLevel >= target) {
            return;
        }

        // Simulated charging estimate.
        int estimatedMinutes = target - batteryLevel;

        chargingState.setValue(new ChargingState(
                batteryLevel,
                target,
                currentState.isCableConnected(),
                currentState.isParked(),
                ChargingStatus.ACTIVE,
                estimatedMinutes,
                58.0,
                null
        ));
    }
}