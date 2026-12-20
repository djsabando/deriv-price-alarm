# Deriv Price Alarm

A native Android application for real-time market price monitoring and
customizable audible alerts using the Deriv WebSocket API.

## Project status

- Target release: v1.0.0 (versionName 1.0.0, versionCode 2; not yet published).
- Android application built with Kotlin, Jetpack Compose and Material 3.
- Minimum Android version: API 26.
- Intended distribution: private signed APK.

## Features

- Simultaneous live monitoring of Boom 1000, Boom 900, Crash 900 and Crash 600.
- Automatic WebSocket reconnection and resubscription, heartbeat and
  per-instrument price watchdog.
- Multiple independent, persistent price alarms, with IN and TP types and
  automatically determined trigger directions.
- Tap to edit an alarm; saving an edited alarm reactivates it.
- Swipe left or right to delete an alarm; the edit form retains explicit
  deletion confirmation.
- On an IN trigger, create a separate, active TP alarm at the IN target
  plus 10 points for Boom or minus 10 points for Crash.
- Triggered-alarm presentation with a red IN or green TP session accent,
  looping sound and a global stop action.
- Configurable IN and TP sounds (system alarm or custom audio).
  Bundled audio remains available internally as a playback fallback.
- Alarm playback uses the Android alarm volume.
- Foreground monitoring service, persistent notification, renewable partial
  wake lock, and locked-screen alarm presentation where permitted by Android.
- Configurable audible connection warnings.
- Light and dark appearance and persistent settings.

## Architecture

| Component | Responsibility |
| --- | --- |
| MainActivity / AlarmActivity | Main UI and triggered-alarm presentation |
| AppNavHost / AppViewModel | Compose navigation, UI state and service interaction |
| PriceMonitoringService | Background monitoring and alarm orchestration |
| WebSocketClient | Market subscriptions, heartbeat and reconnection |
| PriceAlarmController | Alarm management, evaluation and automatic TP generation |
| AlarmStorage / PriceAlarmStorage | Alarm persistence using SharedPreferences |
| AlarmManager | Alarm audio and fallback playback |
| SettingsRepository | Preferences using DataStore |
| PriceAlarm / MarketSymbol | Domain data and supported instruments |

## Build and test on Windows

1. Clone the repository and open it in Android Studio.
2. Sync Gradle and connect an emulator or Android device.
3. Grant notification permissions as requested; check relevant Android
   battery and full-screen alarm settings for reliable presentation.

From the repository root in PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:installDebug
```

The connected tests and installation require an available Android device or
emulator. A distribution APK requires release signing; signing credentials
and keys must never be committed to the repository.

## Known limitations and future work

- Only the four supported indices are currently available; configurable
  instruments are deferred.
- Additional handling of outdated displayed quotations is deferred.
- When storage is known to be blocked following a failed recovery, manual
  alarm changes are refused. Recovered alarms may still trigger while
  in-memory changes may not persist. Normal asynchronous writes are not
  independently confirmed as durable.
- Monitoring and alarm presentation depend on network availability and
  Android restrictions, including notification permissions, battery policy,
  alarm volume and Do Not Disturb. Monitoring after force-stop or device
  reboot is not guaranteed.
- Focused physical-device checks have been reported successful on Pixel 8a
  (15/15). The project-specific regression suite contains 106 tests
  (69 JVM and 37 instrumented), excluding two example tests; the developer
  confirmed the requested checks. Raw execution reports were not supplied.
- Controlled duration/battery tests remain in follow-up; systematic
  Do Not Disturb testing and final signed APK validation/upgrade checks
  are still outstanding.

## Documentation

- [Functional requirements](docs/functional-requirements.md)
- [UI design](docs/ui-design.md)
- [Implementation roadmap](docs/implementation-roadmap.md)
- [Changelog](CHANGELOG.md)

## Disclaimer

This is an independent price monitoring and notification tool. It does not
execute trades, provide financial advice or guarantee delivery of alerts.
It is not officially affiliated with Deriv.
