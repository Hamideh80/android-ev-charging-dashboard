# android-ev-charging-dashboard

# EV Charging Dashboard

A native Android automotive infotainment UI prototype that provides
real-time-style charging information for a parked electric vehicle.

Designed in Figma and implemented using Java, XML, native Android
Views, and custom Canvas-based graphics.

## Overview

The project demonstrates a complete design-to-development workflow,
from reusable Figma components and design tokens to a responsive,
interactive Android Automotive dashboard.

![Charging Dashboard](screenshots/charging_active.png)

## Features

- Responsive landscape dashboard
- Custom Canvas-based battery progress indicator
- Independent charge target visualization
- Synchronized circular and horizontal progress animations
- Reusable native Android UI components
- Lifecycle-aware MVVM architecture using LiveData
- Immutable charging state model
- Interactive charging scenario selector
- Independent cable connection and charging activity states
- Handling of unavailable charging metrics
- Dynamic charging actions and disabled button states
- Basic accessibility descriptions and system animation support

## Charging Scenarios

| Scenario | Battery | Connection | Charging activity |
|---|---:|---|---|
| Active | 62% | Connected | Charging now |
| Completed | 80% | Connected | Charging complete |
| Scheduled | 45% | Connected | Scheduled for 11:00 PM |
| Disconnected | 45% | Not connected | Not charging |
| Error | 62% | Connected | Charging interrupted |

All five scenarios can be accessed through the Demo states menu.

Charging activity and physical cable connection are modeled
independently. Unknown charging power is displayed as Unavailable
rather than incorrectly representing it as zero.

## UI/UX Design

The dashboard was designed in Figma using a reusable
component system, consistent typography, color tokens,
and a 1280 × 720 landscape prototype.

[View the Figma design](https://www.figma.com/design/zNh2t3pMvtaOqgKCrJalnw/EV-Charging-%E2%80%94-Android-UI-Portfolio?node-id=1-3&t=iBOg3okFV8iI11qj-1
)

## Screenshots

### Active charging
![Active](screenshots/charging_active.png)

### Charging completed
![Completed](screenshots/charging_completed.png)

### Scheduled charging
![Scheduled](screenshots/charging_scheduled.png)

### Disconnected
![Disconnected](screenshots/charging_disconnected.png)

### Charging interrupted
![Error](screenshots/charging_error.png)

### Demo
[Watch the demo video](screenshots/charging_demo.webm)

## Technology Stack

- Java
- XML Layouts
- Android SDK
- AndroidX
- ConstraintLayout
- Material Components
- Canvas and Paint
- ValueAnimator
- ViewModel and LiveData
- Gradle
- Figma
- Android Studio
- Android Automotive OS Emulator

## Architecture

The application follows the MVVM architectural pattern
with unidirectional state updates.

```mermaid
flowchart TD
    A[MainActivity] -->|User actions| B[ChargingViewModel]
    B -->|Creates| C[Immutable ChargingState]
    C -->|LiveData observer| A
    A --> D[Reusable Native UI Components]
```

### Project Structure

```text
com.portfolio.evcharging/
├── MainActivity.java
├── model/
│   ├── ChargingState.java
│   └── ChargingStatus.java
├── viewmodel/
│   └── ChargingViewModel.java
└── ui/
    └── components/
        ├── BatteryIndicatorView.java
        ├── ChargeTargetProgressView.java
        ├── MetricCardView.java
        ├── ChargingActivityView.java
        └── CableConnectionView.java
```

## Engineering Highlights

### Custom graphics

Battery indicators are rendered using native Android Canvas and Paint,
without third-party progress indicator libraries.

### Adaptive typography

Text is measured and dynamically scaled using a binary search
algorithm to fit within the circular battery indicator.

### Synchronized animations

A shared ValueAnimator synchronizes both progress indicators.
Actual charging state is separated from animated display values.

### Responsive design

The landscape layout adapts to the available application viewport
while accounting for Android Automotive system controls.

## Running the Application

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle dependencies.
4. Select a landscape Android Automotive OS emulator.
5. Build and run the application.
6. Use the Demo states menu to explore charging scenarios.

Minimum Android SDK: API 30.

## Prototype Scope

This is an independent automotive HMI portfolio project.

All vehicle information, charging estimates, and charging actions
are simulated. The application does not communicate with a real
vehicle, charging station, or manufacturer-specific vehicle API.

## Author

Hamideh Ahooei

Android Development | UI Engineering | Design-to-Code
