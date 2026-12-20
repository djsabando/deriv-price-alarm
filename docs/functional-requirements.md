# Deriv Price Alarm — Functional Requirements

| Property | Value |
|---|---|
| Project | Deriv Price Alarm |
| Target version | v1.0.0 (planned stable release) |
| Baseline version | v0.1.0 |
| Platform | Android |
| Development branch | develop |
| Status | v1.0.0 release candidate; hardening and focused Pixel validation reported successful; signing and Git closure pending |
| Current release preparation branch | fix/release-hardening |

## 1. Project Overview

Deriv Price Alarm is an Android application designed to monitor
real-time market prices and notify users through audible alarms
when predefined price conditions are met.

The application focuses exclusively on price monitoring and
alert management. It does not execute trades, generate trading
signals, or perform technical market analysis.

## 2. Supported Instruments

The application shall monitor the following instruments:

| Instrument | API Symbol |
|---|---|
| Boom 1000 | BOOM1000 |
| Boom 900 | BOOM900 |
| Crash 900 | CRASH900 |
| Crash 600 | CRASH600 |

All four instruments shall be monitored simultaneously. These are the fixed supported instruments for v1.0.0. A configurable instrument catalog is a future enhancement, not part of this release.

## 3. Alarm Management

### FR-001 — Multiple Alarms

The application shall allow users to configure multiple
independent alarms for each supported instrument.

No artificial limit shall be imposed on the number of alarms.

### FR-002 — Alarm Types

The application shall support two alarm types:

- IN (Entry): price alert intended for entry monitoring.
- TP (Take Profit): price alert intended for exit monitoring.

Alarm type and alarm status shall be treated as separate
properties.

### FR-003 — Automatic Alarm Direction

The alarm direction shall be automatically determined by
the selected instrument and alarm type.

| Instrument | IN Condition | TP Condition |
|---|---|---|
| Boom 1000 | Price <= Target | Price >= Target |
| Boom 900 | Price <= Target | Price >= Target |
| Crash 900 | Price >= Target | Price <= Target |
| Crash 600 | Price >= Target | Price <= Target |

Users shall not manually select the alarm direction.

### FR-004 — Independent Alarms and Automatic TP Generation

IN and TP alarms remain independent records. Users may create either
type manually and manage each alarm independently.

Whenever an active IN alarm triggers, the controller shall create one
new active TP alarm for the same instrument, using the IN alarm's
configured target price (not the detected market price):

| Instrument | Automatic TP target | TP condition |
|---|---|---|
| Boom 1000 | IN target + 10.0 | Price >= TP target |
| Boom 900 | IN target + 10.0 | Price >= TP target |
| Crash 900 | IN target - 10.0 | Price <= TP target |
| Crash 600 | IN target - 10.0 | Price <= TP target |

The offset is fixed at 10 price units, not a percentage, and is not
user-configurable. For example, Boom 1000 IN at 16234.0 creates an
active TP at 16244.0, even if the observed trigger price differs.

The original IN becomes triggered and inactive. The generated TP
has its own new identifier, is active and not triggered, and is
inserted at the start of the list. The controller persists the
triggered IN and generated TP together before notifying the trigger
listener. The generated TP participates in evaluation on subsequent
price updates, not in the originating tick's trigger set.

Repeated ticks shall not generate another TP for an already-triggered
IN. A manually rearmed IN can generate a new independent TP when it
triggers again. Several IN alarms may each generate their own TP.
A TP trigger shall not create another alarm. If the calculated target
is non-finite or non-positive, the TP shall not be created; the IN
still triggers normally.

Generated TP alarms can be edited, disabled, rearmed and deleted
like manually created alarms. No persistent parent-child relationship,
cascading edits/deletion, automatic order placement or trade execution
is introduced.

### FR-005 — Alarm Creation

The alarm creation form shall contain:

- Instrument selection.
- Alarm type selection (IN or TP).
- Target price input.
- Automatically calculated direction.
- Description of the triggering condition.
- Create alarm action.

Creation is accessed from the Alarms screen, including when opened
from a Home instrument card. A new alarm is active and not triggered.

The target price must be a valid, finite, positive number.

### FR-006 — Alarm Editing

Users shall be able to modify an existing alarm's instrument,
alarm type and target price. The direction shall be recalculated
automatically.

Tapping an alarm card opens the shared form in editing mode
with its existing values preloaded. The form provides Eliminar and
Guardar actions. Successfully saving an edit shall preserve the
alarm identifier and list position, activate the alarm and reset its
triggered status (isActive = true, isTriggered = false), regardless
of its previous state.

Invalid prices cannot be saved. If the current price already meets
the condition, the immediate-trigger warning and confirmation shall
be preserved. Saving after confirmation permits evaluation on a
subsequent quotation. Leaving without saving or cancelling a
confirmation shall not modify the alarm.

### FR-007 — Alarm Deletion

Users shall be able to permanently delete individual alarms from
Home and Alarms by swiping an alarm card horizontally in either
direction. A completed dismissal immediately deletes the alarm
without a confirmation dialog. An incomplete dismissal returns the
card to its original position.

The Edit Alarm form also exposes an Eliminar action; deletion from
that action requires explicit confirmation. Both paths persist removal
and update the alarm lists. Deleting one alarm does not delete another,
including a TP generated from that alarm.

Alarm duplication and undo are not required.

### FR-008 — Alarm Status

Each alarm shall have one of the following statuses:

- Active: currently monitoring its price condition.
- Inactive: manually disabled by the user.
- Triggered: its target condition has been satisfied.

Triggered alarms shall be automatically deactivated.

### FR-009 — Alarm Reactivation

Users shall be able to reactivate inactive or triggered alarms.

Reactivation shall reset the triggered status and resume
price condition monitoring.

### FR-010 — Alarm Persistence

Configured alarms and their statuses shall persist across:

- Application closure.
- Activity recreation.
- Service restart.
- Application relaunch.

New manually created and automatically generated TP alarms shall
appear first in Home and Alarms. Editing,
activation and deactivation shall preserve their positions.
The stored list order shall persist across relaunches.

Existing alarms from v0.1.0 shall be migrated without
unintentionally changing their triggering conditions.

If storage is known to be blocked because the existing alarm data
could not be safely loaded or backed up before migration/recovery,
manual creation, editing, deletion and activation changes shall be
rejected rather than reported as saved. The original stored data
shall not be overwritten. The interface shall explain the problem.

Recoverable alarms may continue to be evaluated and sound in memory;
trigger-state changes and automatically generated TP alarms may
not be persisted in this condition. Stopping active alarm audio
remains available. Normal writes use asynchronous SharedPreferences
apply(); this change does not establish durable confirmation of
each write or automatic repair of corrupt data.

## 4. Application Screens

### FR-011 — Home Screen

The home screen shall display:

- Application header.
- Settings shortcut.
- Global monitoring status.
- Number of healthy instruments.
- Four instrument cards in a 2x2 grid.
- Real-time instrument prices.
- Active alarm count per instrument.
- Alarm summary and View All action.
- Alarm cards with tap-to-edit, activation switches and swipe-to-delete.
- Bottom navigation.

Home shall not provide a New Alarm button. Users create alarms
from Alarms (including instrument-filtered navigation).

### FR-012 — Instrument-Based Alarm Navigation

Selecting an instrument card shall open the Alarm Management
screen with the corresponding instrument filter applied and
no status filter applied.

A dedicated instrument detail screen is not required.
Price charts and technical analysis tools are not required.

### FR-013 — Alarm Management Screen

The alarm management screen shall display:

- Total alarm count.
- Active alarm count.
- Triggered alarm count.
- Instrument filter.
- Status filter.
- Alarm list.
- New alarm action.

Available status filters:

- All.
- Active.
- Inactive.
- Triggered.

Each alarm card shall provide:

- Instrument name.
- Alarm type.
- Target price.
- Triggering direction expressed through the comparison operator.
- Current status.
- Activation switch, independent of card editing.
- Tap-to-edit navigation.
- Bidirectional swipe-to-delete without confirmation.

No vertical ellipsis or inline contextual action row shall be shown.

### FR-014 — Settings Screen

The settings screen shall contain the following sections:

#### Appearance

- Dark mode switch.

#### Sounds

- IN alarm sound.
- TP alarm sound.

#### Monitoring

- Monitoring service status.
- Connection warning switch.

#### Battery

- Battery optimization status.

#### Information

- Application name.
- Application version derived from BuildConfig.VERSION_NAME (1.0.0; versionCode 2).

### FR-015 — Navigation

The application shall provide three primary navigation
destinations:

- Home.
- Alarms.
- Settings.

Alarm forms, sound selection and triggered alarm presentation
shall be secondary destinations. Bottom navigation shall be
visible only on primary destinations. Selecting the Alarms tab
or View All from Home shall reset instrument and status filters.
Application NavHost transitions shall be immediate (no entry, exit
or back-stack fade/slide animation). Component gestures and Android
system transitions are not disabled by this requirement.

## 5. Sound Management

### FR-016 — Independent Alarm Sounds

IN and TP alarms shall support independently configurable
sounds.

Users shall be able to distinguish alarm types without
looking at the device.

### FR-017 — Sound Selection

Users shall independently select the Android default alarm sound or a supported custom device alarm tone for IN and TP. Changes require explicit saving. The bundled sound is retained as an internal fallback, not a separate selectable option. Playback shall attempt alternative sound sources if the preferred source fails. If all sources fail, the active session and its visual controls remain available and an audio failure is displayed.

### FR-018 — Continuous Playback

Price alarm sounds shall play continuously until manually
stopped by the user.

### FR-019 — Global Stop Action

The application shall provide a single global action
to stop all currently sounding price alarms.

Stopping the sound shall not stop the monitoring service.

### FR-020 — Simultaneous Alarms

If another alarm triggers while a price alarm is sounding:

- The existing sound shall continue playing.
- The newly triggered alarm shall be registered.
- Its details shall be added to the triggered alarm screen.
- Multiple sounds shall not overlap.
- The global stop action shall remain available.

The sound of the first triggered alarm shall take priority
until playback is stopped. The session remains active even if audio fails. Stopping clears the active session, preserves the persisted triggered status of alarms, and returns directly to the previous screen without a confirmation screen.

### FR-021 — Alarm Volume

Playback shall use the Android system alarm volume. The
application shall not provide a separate volume control or
change the system alarm volume automatically.

### FR-022 — Sound Testing (Removed from Scope)

A dedicated in-app sound testing control is not required.
Audio playback shall still be validated during development.

## 6. Triggered Alarm Screen

### FR-023 — Triggered Alarm Information

When an alarm triggers, the application shall present:

- Instrument name.
- Alarm type.
- Target price.
- Triggering condition.
- Detected price.
- Trigger timestamp.
- Global stop sound action.
- Current monitoring status.

Session presentation uses the first triggered alarm's type: IN uses
the danger/rose-red accent and TP uses the success/green accent.
The circular indicator tint, ringing bell, "¡Alarma activada!" title
and global stop button use the same session accent. Audio failure
and connection status keep their existing semantic colors.

### FR-024 — Multiple Triggered Alarms

The triggered alarm screen shall support displaying
multiple alarms within the same active alarm session. The first
triggered alarm determines the session accent and audio priority;
no additional mixed IN/TP session policy is required.

### FR-025 — Locked Screen Behavior

The intended behavior when a price alarm triggers while
the device is locked is to:

- Wake the device screen.
- Present the triggered alarm information.
- Allow the user to stop the alarm without unlocking.
- Continue audible playback until manually stopped.

Implementation is subject to Android permissions,
full-screen intent restrictions, and device capabilities.

No additional in-app full-screen permission settings or prompts are required. The service checks system eligibility before requesting full-screen presentation. Automatic presentation cannot be guaranteed if Android denies access.

A notification-based stop action shall remain available
as a fallback, subject to system notification permissions.

## 7. Monitoring and Connectivity

### FR-026 — Real-Time Monitoring

The application shall receive real-time price updates
through the Deriv WebSocket API.

### FR-027 — Background Monitoring

The monitoring service shall continue operating when:

- The application is minimized.
- The device screen is turned off.
- The application is removed from recent applications.

Operation remains subject to Android system restrictions.

### FR-028 — Automatic Reconnection

The application shall automatically attempt to reconnect
after a WebSocket connection failure.

All supported instruments shall be resubscribed after
reconnection.

### FR-029 — Connection Heartbeat

The application shall maintain the WebSocket connection
using periodic heartbeat messages.

### FR-030 — Price Watchdog

The application shall monitor the freshness of price
updates for each supported instrument.

The existing watchdog configuration shall be preserved:

- Watchdog interval: 5 seconds.
- Price update timeout: 30 seconds.
- Reconnection delay: 5 seconds.
- Heartbeat interval: 30 seconds.

A stale price stream shall initiate controlled reconnection.
Additional client-side invalidation of stale displayed quotations
and blocking form actions based on quotation freshness are
deferred; the existing price watchdog is unchanged.

### FR-031 — Monitoring Notification

A persistent foreground service notification communicates monitoring health. A separate high-priority alarm notification presents active session information, opens the alarm presentation and provides a global stop action. Stopping the session removes the alarm notification without removing the monitoring notification. Alarm notification audio is managed by the application playback engine rather than duplicated by the notification channel.

### FR-032 — Connection Warning

The application shall provide an audible warning after
120 seconds of continuous unhealthy monitoring.

The warning shall repeat every 120 seconds while
the unhealthy condition persists.

Connection warnings shall not interrupt active price alarms.

Users shall be able to enable or disable audible
connection warnings from Settings. This preference shall affect
only audible connection warnings, not monitoring, reconnection
or price alarm evaluation.

### FR-033 — Battery Optimization

The application shall display the current battery
optimization status and provide access to the relevant
Android settings.

### FR-034 — Wake Lock Management

The existing partial wake lock mechanism and its renewal
strategy shall be preserved to support background monitoring.

## 8. Appearance and Preferences

### FR-035 — Application Themes

The application shall support:

- Dark Mode.
- Light Mode.

Dark Mode shall be the default appearance.

### FR-036 — Theme Switching

Users shall be able to switch themes through a toggle
located exclusively in the Settings screen.

Theme changes shall apply throughout the application.

### FR-037 — Preference Persistence

The application shall persist user preferences, including:

- Selected theme.
- IN alarm sound.
- TP alarm sound.
- Connection warning preference.

Changing appearance preferences shall not interrupt
the monitoring service.

## 9. Non-Functional Requirements

### NFR-001 — Reliability

Price monitoring and alarm evaluation shall operate
independently of the user interface lifecycle.

### NFR-002 — Responsiveness

Price updates shall not block user interactions or
cause unnecessary interface delays.

### NFR-003 — Maintainability

The application shall maintain separation between:

- User interface.
- Domain logic.
- Alarm persistence.
- User preferences.
- WebSocket communication.
- Background monitoring.
- Audio playback.

Detailed per-tick and triggered-alarm price/identifier logs shall
be limited to Debug builds. Release builds retain general alarm
event, connection, and warning/error diagnostics. Explicit sound
preference and settings logs shall omit custom sound URI values.

### NFR-004 — Usability

The interface shall prioritize:

- Clear price presentation.
- Fast alarm creation.
- Consistent navigation.
- Immediate alarm identification.
- Accessible controls.
- Minimal configuration errors.
- Direct alarm editing by tapping the card.
- Bidirectional swipe deletion and balanced form actions.
- Immediate application navigation.

### NFR-005 — Battery Efficiency

Background monitoring shall avoid unnecessary
processing and resource consumption.

Battery consumption shall be evaluated through
extended physical-device testing.

### NFR-006 — Backward Compatibility

The migration to v1.0.0 shall preserve the functional
capabilities established in v0.1.0.

### NFR-007 — Device Compatibility

The application shall maintain its configured minimum
Android SDK level of API 26.

Features requiring newer Android versions shall be
implemented with appropriate compatibility handling.

## 10. Out of Scope

The following features are excluded from v1.0.0:

- Automated trading.
- Trade execution.
- Trading signals.
- Technical analysis tools.
- Price charts.
- Historical market data visualization.
- Persistent IN/TP linking, cascading alarm modifications or deletion.
- User-configurable automatic TP offsets.
- Dynamic instrument discovery, addition, removal and subscriptions.
- Alarm duplication.
- Dedicated instrument detail screen.
- In-app alarm volume and dedicated sound testing controls.
- Additional stale-quotation display and form-handling safeguards.
- Durable write acknowledgement and interactive alarm-data repair.

## 11. Validation Requirements

The application shall be tested for:

- Alarm creation from Alarms and tap-to-edit from Home and Alarms.
- Edit-and-save reactivation, including triggered and inactive alarms.
- Form deletion confirmation and cancellation; bidirectional swipe deletion
  without confirmation, incomplete swipes, and persisted removal.
- Matching form action dimensions and immediate navigation.
- Newest-first ordering and position preservation.
- Instrument navigation and filter reset.
- Automatic direction calculation.
- Alarm activation and deactivation.
- Alarm deletion and persistence.
- Independent IN and TP records and fixed-offset TP generation on IN trigger.
- All four instrument directions, programmed target reference, next-tick
  evaluation, duplicate prevention, rearming, invalid TP targets and persistence.
- Triggered session accent for IN and TP in both themes.
- Independent sound configuration.
- Simultaneous alarm triggering.
- Global sound stopping.
- Theme switching and persistence.
- WebSocket reconnection.
- Watchdog recovery.
- Connection warnings.
- Background monitoring.
- Locked screen alarm behavior.
- Battery optimization handling.
- Extended monitoring stability.
- Migration of existing alarms.
- Rejection of manual mutations while alarm storage is known to be
  write-blocked, preservation of original data, and continued
  in-memory triggering of recoverable alarms.

See the roadmap for developer-reported results and remaining release checks.

## 12. Implementation Considerations

The following details require validation during development:

- Android full-screen intent availability.
- Locked screen presentation restrictions.
- Notification permissions.
- Do Not Disturb behavior.
- Device-specific battery restrictions.
- Extended and overnight monitoring reliability.
- Existing alarm data migration.

The focused Pixel 8a conditions reported in Section 16 have been
checked on that device; they do not establish universal Android
behavior. Systematic Do Not Disturb, controlled endurance/battery
testing, and the final signed release installation/upgrade remain
follow-up checks.


## 13. Phase 8 Implementation Status

Historical milestone (before Phases 9 and 10). The Compose interface
now uses live service data through AppUiState and AppViewModel.
Alarm management, navigation, theme persistence, native sound
selection and battery settings access have been integrated.

The developer reported 35 of 35 functional checks passed, including
reconnection, alarm management, preference persistence, continuous
playback, global stopping and background monitoring. These results
do not establish extended or overnight reliability.

The existing global stop action is available through a provisional
Compose dialog. Structured trigger records, timestamps, final alarm
presentation and locked-screen controls remain Phase 9 requirements.
Sound preferences are saved independently, but playback does not yet
consume them. The connection warning preference is persisted but
not yet applied to the service; this integration is deferred to Phase 9.

The 82 automated tests passed in Phase 7; their Phase 8 rerun,
post-cleanup build verification were not separately confirmed at this
milestone. Phase 8 Git closure was subsequently confirmed by the developer.

## 14. Phase 9 Implementation Status

Phase 9 supersedes the interim limitations described in Section 13. Independent sound preferences are consumed by the service, with fallback playback and explicit failure handling. Connection warnings are applied after 120 seconds of unhealthy monitoring and repeat at 120-second intervals, without interrupting price alarms. Structured trigger records, simultaneous sessions, separate notifications and coordinated foreground/locked-screen presentation are implemented.

The developer reported successful regression checks (84 expected automated tests: 48 unit, 17 storage and 19 settings), emulator and Pixel 8a lock-screen validation, and post-cleanup installation. Raw test reports were not supplied. Full-screen eligibility remains system-controlled. Extended endurance, reboot URI access and systematic Do Not Disturb testing were outstanding at this milestone. Later focused Pixel testing includes reboot URI access (Section 16). Phase 9 Git closure was subsequently confirmed by the developer.

## 15. Phase 10 UX Refinement Status

The user-approved changes in Sections 3, 4, 6 and 9 are implemented
in the feature/ux-refinement source snapshot reviewed for consolidation
(40.0.7, 2026-12-16). They supersede the earlier Home creation action,
context menu, edit-state preservation, universal deletion confirmation,
manual-only TP creation and uniform red/rose alarm presentation.

The developer reported these successful regression rounds:

| Validation round | Automated | Emulator | Pixel 8a |
|---|---:|---:|---:|
| 40.0.6 — Full regression | 100/100 | 27/27 | 16/16 |
| 40.0.6.1.4 — Final UX regression | 100/100 | 20/20 | 12/12 |

The automated suite comprises 64 project JVM tests, 17 storage
instrumentation tests and 19 settings instrumentation tests (excluding
example tests). The final round totals 132/132 reported checks;
the earlier round is separate, not an additional unique test count.
Source inspection confirms these project test counts and the relevant
UX/domain implementations. Test executions were reported by the developer;
raw reports were not supplied for independent verification.

The developer also reported stable practical daily use. Controlled
endurance and battery measurement were not established by these
regression rounds.

The developer supplied feature-branch commit and push results
(1a2e8b8 on feature/ux-refinement). A later release-review source
snapshot contains the consolidated UX implementation, and the
developer reported a clean fix/release-hardening branch.
The remote merge state has not been independently inspected.
v1.0.0 remains a release candidate; dynamic instrument selection
is a future enhancement.

## 16. Phase 11 — Release Hardening Status (40.1)

Consolidation date: 2026-12-19.

- Application metadata is aligned with versionName 1.0.0 and
  versionCode 2. Settings displays the actual build version.
- The dependency and Android permissions review is complete as
  reported; OkHttp resolves to 4.12.1.
- Storage write-block detection and user-operation rejection are
  implemented (FR-010). No change to the existing asynchronous
  persistence mechanism or stale-quotation behavior.
- The unused price simulator is removed as part of cleanup.
  Detailed tick and trigger logs are Debug-only; ordinary
  diagnostics remain available.
- The consolidated package compiled successfully after resolving
  mismatched controller/service files. The developer subsequently
  confirmed Debug/Release builds, automated checks, and alarm
  behavior. The project suite contains 69 JVM and 37 instrumented
  tests (106 total, excluding the two example tests).
- The developer explicitly confirmed 15/15 focused Pixel 8a
  checks (40.1.6.1), covering network changes/reconnection,
  background and locked-screen monitoring, IN/TP alerts,
  sound choice, notification stop, and persistence/custom sound
  after reboot and reopening the app.
- Controlled 30-minute, 2-hour, 8-hour, and 24-hour duration
  results and measured battery consumption have not been supplied.
  The developer agreed to continue these checks in ordinary use
  while release preparation proceeds (40.1.6.2). Systematic
  Do Not Disturb behavior also remains a follow-up item.
- Signing, final signed APK validation, older-build installation
  migration and stable Git release/tag remain pending.

The execution results in this document are developer-reported,
not independent Gradle runs or raw test reports. The application
is an alerting tool and does not guarantee continuous monitoring or
delivery of price alerts.
