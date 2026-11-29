
# Deriv Price Alarm

A native Android application for real-time price monitoring
and customizable price alerts using the Deriv WebSocket API.

## Project Status

- Current version: v0.1.0
- Status: Active development
- Platform: Android
- Language: Kotlin

## Features

### Real-Time Market Monitoring

- Live price updates through WebSocket connections.
- Simultaneous monitoring of multiple instruments.
- Automatic reconnection and subscription recovery.
- Heartbeat mechanism to maintain connection stability.

### Supported Instruments

- Boom 1000
- Boom 900
- Crash 900
- Crash 600

### Price Alarms

- Multiple independent alarms per instrument.
- Ascending and descending price thresholds.
- Persistent alarm storage.
- Individual alarm activation and deactivation.
- Looping alarm sound.
- Centralized alarm sound management.
- Alarm dismissal from Android notifications.

### Background Monitoring

- Android Foreground Service.
- Monitoring while the screen is locked.
- Persistent notification with connection status.
- Partial WakeLock with automatic renewal.
- Battery optimization management.

### Connection Reliability

- Automatic WebSocket reconnection.
- Independent tick monitoring for each instrument.
- Watchdog for stale price detection.
- Forced reconnection when price updates stop.
- Audible warnings for prolonged connectivity issues.

## Technologies

- Kotlin
- Android SDK
- AndroidX
- OkHttp
- WebSocket API
- JSON
- SharedPreferences
- Android Foreground Services
- MediaPlayer
- ToneGenerator
- Gradle

## Architecture

The application separates the user interface, market
monitoring, alarm management, and persistent storage.

| Component | Responsibility |
| --- | --- |
| MainActivity | User interface and service interaction |
| PriceMonitoringService | Background monitoring and orchestration |
| WebSocketClient | WebSocket communication and reconnection |
| PriceAlarmController | Alarm management and evaluation |
| PriceAlarmStorage | Persistent alarm storage |
| PriceAlarm | Alarm data model |
| MarketSymbol | Supported market definitions |
| AlarmManager | Audio playback management |
| PriceSimulator | Price simulation for testing |

## Getting Started

### Requirements

- Android Studio
- Android SDK
- Internet connection
- Android emulator or physical device

### Installation

1. Clone the repository.
2. Open the project in Android Studio.
3. Synchronize Gradle dependencies.
4. Build and run the application.
5. Grant notification permissions when requested.
6. Configure battery optimization settings for reliable
   background monitoring.

## Roadmap

- [x] Real-time WebSocket integration
- [x] Multiple price alarms
- [x] Persistent alarm storage
- [x] Background monitoring
- [x] Automatic reconnection
- [x] Connection watchdog
- [x] Connectivity warnings
- [x] WakeLock renewal
- [ ] Jetpack Compose migration
- [ ] Modern Material 3 user interface
- [ ] Alarm editing and filtering
- [ ] Customizable sound settings
- [ ] Configurable connectivity warnings
- [ ] Extended overnight reliability testing
- [ ] Production release

## Disclaimer

This application is an independent price monitoring and
notification tool. It does not execute trades or provide
financial advice.

Price alerts depend on network availability, Android system
restrictions, and external API availability. Continuous
monitoring and alert delivery cannot be guaranteed.

This project is not officially affiliated with Deriv.
