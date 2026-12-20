# Changelog

All notable changes to Deriv Price Alarm are documented here.

## [Unreleased] — Target v1.0.0

Application metadata: versionName 1.0.0, versionCode 2.
Release preparation; no release date is assigned until approval.

### Added

- Jetpack Compose and Material 3 user interface with light/dark themes,
  primary navigation, alarm management, instrument filtering and Settings.
- IN and TP alarm types with automatic threshold directions for Boom 1000,
  Boom 900, Crash 900 and Crash 600.
- Separate system/custom sound preferences for IN and TP.
- Triggered alarm presentation with session-specific IN (danger) and
  TP (success) accents, global stop action and eligible lock-screen
  presentation; notification stop fallback.
- Automatic independent active TP generation when an IN triggers, offset
  by +10 points for Boom and -10 for Crash, using the programmed IN target.
- Bidirectional alarm-card swipe deletion without confirmation.
- Storage error feedback and refusal of manual alarm changes when
  storage is known to be write-blocked.

### Changed

- New alarms (including generated TP) appear first. Direct tap-to-edit
  replaces the card context menu. Saving an edit reactivates the alarm
  and preserves its identity/list position.
- Creation is accessed from Alarms; the edit form uses equal-sized
  Delete/Save actions and retains explicit delete confirmation.
- Application navigation animations removed.
- Final minimalist adaptive and monochrome launcher icon.
- Settings displays the actual build version.
- OkHttp upgraded to 4.12.1.
- Detailed per-tick and alarm price/identifier logs restricted to Debug.
  Settings and explicit sound preference logs omit custom audio URI values.
- Updated README, functional requirements, UI specification and roadmap.

### Removed

- Home create-alarm button and three-dot alarm context menu.
- In-app alarm volume and sound-test controls; uses system alarm volume.
- Bundled sound as a visible selection option (retained as fallback).
- Unused PriceSimulator class.

### Validation and release status

- Final UX regression: 100/100 automated, 20/20 emulator and 12/12
  Pixel 8a checks, reported by the developer.
- Consolidated release-hardening package: developer confirmed successful
  builds and requested checks after resolving controller/service
  incompatibility. Project test suite contains 69 JVM and 37 instrumented
  tests (106 total, excluding examples).
- Focused Pixel 8a validation: 15/15 successful, explicitly reported.
- All test executions above are developer-reported; no raw reports are
  attached and no independent Gradle rerun is asserted.
- Signed release APK validation, signing, upgrade verification, stable
  branch and release tag remain pending.

### Known limitations / deferred

- Additional stale displayed quotation handling remains deferred;
  existing watchdog/reconnection continues.
- When writes are blocked following failed recovery, recovered alarms
  may still sound but trigger/TP changes may remain in memory. Normal
  asynchronous writes are not guaranteed durable individually.
- Controlled duration testing, battery measurement, and systematic Do
  Not Disturb checks remain follow-up items.
- Dynamic instrument selection and automatic restoration of sounding
  sessions across process death are not included.

## [0.1.0] — Baseline

- Initial native Android price monitoring and persistent price alerts,
  real-time WebSocket subscriptions, reconnection, heartbeat, watchdog,
  background service and alarm audio. Detailed historical development
  milestones are retained in the implementation roadmap.
