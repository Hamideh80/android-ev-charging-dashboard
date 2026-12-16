package com.portfolio.evcharging.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

public final class ChargingState {

    private final int batteryLevel;
    private final int chargeTarget;

    private final boolean cableConnected;
    private final boolean parked;

    @NonNull
    private final ChargingStatus status;

    @Nullable
    private final Integer remainingMinutes;

    @Nullable
    private final Double chargingPower;

    @Nullable
    private final String scheduledStartTime;

    public ChargingState(
            int batteryLevel,
            int chargeTarget,
            boolean cableConnected,
            boolean parked,
            @NonNull ChargingStatus status,
            @Nullable Integer remainingMinutes,
            @Nullable Double chargingPower,
            @Nullable String scheduledStartTime) {

        this.batteryLevel = validatePercentage(batteryLevel);
        this.chargeTarget = validatePercentage(chargeTarget);

        this.cableConnected = cableConnected;
        this.parked = parked;

        this.status = Objects.requireNonNull(status);

        if (remainingMinutes != null && remainingMinutes < 0) {
            throw new IllegalArgumentException(
                    "Remaining time cannot be negative");
        }

        if (chargingPower != null &&
                (!Double.isFinite(chargingPower)
                        || chargingPower < 0)) {
            throw new IllegalArgumentException(
                    "Charging power must be finite and non-negative");
        }

        this.remainingMinutes = remainingMinutes;
        this.chargingPower = chargingPower;
        this.scheduledStartTime = scheduledStartTime;
    }

    private static int validatePercentage(int value) {

        if (value < 0 || value > 100) {
            throw new IllegalArgumentException(
                    "Percentage must be between 0 and 100");
        }

        return value;
    }

    public int getBatteryLevel() {
        return batteryLevel;
    }

    public int getChargeTarget() {
        return chargeTarget;
    }

    public boolean isCableConnected() {
        return cableConnected;
    }

    public boolean isParked() {
        return parked;
    }

    @NonNull
    public ChargingStatus getStatus() {
        return status;
    }

    @Nullable
    public Integer getRemainingMinutes() {
        return remainingMinutes;
    }

    @Nullable
    public Double getChargingPower() {
        return chargingPower;
    }

    @Nullable
    public String getScheduledStartTime() {
        return scheduledStartTime;
    }
}