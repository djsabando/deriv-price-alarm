# Deriv Price Alarm — Implementation Roadmap

| Property | Value |
|---|---|
| Project | Deriv Price Alarm |
| Baseline version | v0.1.0 |
| Target version | v1.0.0 (planned stable release) |
| Development branch | develop |
| Stable branch | main |
| UI framework | Jetpack Compose |
| Design system | Material 3 |
| Status | v1.0.0 release candidate; hardening and focused Pixel validation reported successful; signing and Git closure pending |
| Current release preparation branch | fix/release-hardening |

## 1. Objective

The objective of the planned v1.0.0 release is to transform the existing
functional application into a modern, maintainable,
and user-friendly Android price monitoring application.

The implementation shall preserve the monitoring
reliability established in v0.1.0 while introducing
the approved functional and visual improvements. The previous v0.2.0
label was an intermediate development target, not the final release.

## 2. Reference Documents

The following documents shall guide implementation:

- functional-requirements.md
- ui-design.md
- implementation-roadmap.md

Functional and visual decisions shall remain consistent
with these documents.

Any significant changes shall be documented before
implementation.

## 3. Development Principles

- Implement incrementally.
- Preserve existing functional capabilities.
- Separate domain logic from presentation.
- Avoid unnecessary architectural complexity.
- Build and test after significant changes.
- Validate each phase before proceeding.
- Use reusable Compose components.
- Maintain backward compatibility.
- Keep the stable branch unchanged until release.

## 4. Current Baseline

### 4.1. Existing Functional Capabilities

- [x] Deriv WebSocket integration.
- [x] Four simultaneous instrument subscriptions.
- [x] Real-time price monitoring.
- [x] Multiple independent price alarms.
- [x] Alarm persistence.
- [x] Alarm activation and deactivation.
- [x] Alarm deletion.
- [x] Foreground monitoring service.
- [x] Automatic reconnection.
- [x] WebSocket heartbeat.
- [x] Instrument price watchdog.
- [x] Monitoring health notification.
- [x] Connection warning sound.
- [x] Continuous price alarm playback.
- [x] Global stop sound action.
- [x] Background monitoring.
- [x] Wake lock management.
- [x] Battery optimization handling.
- [x] Initial physical-device validation.

### 4.2. Development Environment

- [x] Git repository initialized.
- [x] GitHub remote configured.
- [x] Stable main branch.
- [x] v0.1.0 version tag.
- [x] Development branch created.
- [x] Jetpack Compose dependencies configured.
- [x] Material 3 dependencies configured.
- [x] Android SDK 37.2 configured.
- [x] Successful debug compilation.

### 4.3. Pending Baseline Validation

- [ ] Extended physical-device monitoring.
- [ ] Overnight monitoring reliability.
- [ ] Battery consumption measurement.
- [ ] Do Not Disturb behavior.
- [x] Full-screen alarm presentation feasibility on emulator and Pixel 8a
      (subsequently validated in Phase 9, subject to Android eligibility).

## 5. Phase 1 — Documentation

### Objective

Establish the approved functional requirements,
visual specification and implementation sequence.

### Tasks

- [x] Define application scope.
- [x] Approve Home screen.
- [x] Approve alarm types and direction rules.
- [x] Approve alarm creation and editing form.
- [x] Approve alarm management screen.
- [x] Approve instrument navigation (revised in Phase 7).
- [x] Approve Settings screen.
- [x] Approve Dark Mode and Light Mode.
- [x] Approve independent alarm sounds.
- [x] Approve triggered alarm screen.
- [x] Approve simultaneous alarm behavior.
- [x] Create functional requirements document.
- [x] Create UI design specification.
- [x] Finalize implementation roadmap.
- [x] Commit documentation.
- [x] Push documentation to develop.

### Acceptance Criteria

- All approved requirements are documented.
- Visual specifications are available.
- Implementation phases are clearly defined.
- Documentation is committed to GitHub.

## 6. Phase 2 — Domain Model and Alarm Logic

### Objective

Adapt the existing alarm system to support IN and TP
without introducing regressions.

### Dependencies

- Phase 1 completed.

### Tasks

- [x] Review existing domain classes.
- [x] Create AlarmType enum.
- [x] Define automatic direction rules.
- [x] Update MarketSymbol.
- [x] Update PriceAlarm.
- [x] Review alarm status representation.
- [x] Update PriceAlarmController.
- [x] Implement alarm editing.
- [x] Preserve independent alarm behavior.
- [x] Update PriceAlarmStorage.
- [x] Implement backward-compatible data migration.
- [x] Update PriceMonitoringService interfaces.
- [x] Preserve existing alarm triggering behavior.
- [x] Implement domain unit tests.

### Proposed Domain Files

- AlarmType.kt
- MarketSymbol.kt
- PriceAlarm.kt
- PriceAlarmController.kt
- PriceAlarmStorage.kt
- PriceMonitoringService.kt

Additional classes may be introduced when justified.

### Direction Rules

| Instrument | IN | TP |
|---|---|---|
| Boom 1000 | Descending | Ascending |
| Boom 900 | Descending | Ascending |
| Crash 900 | Ascending | Descending |
| Crash 600 | Ascending | Descending |

### Acceptance Criteria

- All eight instrument and alarm type combinations
  calculate the correct direction.
- Exact target prices trigger the corresponding alarm.
- Invalid prices are rejected.
- Existing alarms preserve their triggering conditions.
- Alarm editing does not create duplicate records.
- IN and TP alarms remain independent records (automatic generation
  of an independent TP was added later in Phase 10).
- Existing monitoring and sound playback continue working.

## 7. Phase 3 — Preferences and Application Settings

### Objective

Implement persistent application preferences.

### Dependencies

- Phase 2 completed.

### Tasks

- [x] Define application settings model.
- [x] Implement settings persistence.
- [x] Define default preferences.
- [x] Implement theme preference.
- [x] Implement IN sound preference.
- [x] Implement TP sound preference.
- [x] Implement connection warning preference.
- [x] Implement observable settings state.
- [x] Validate preference persistence.
- [x] Integrate connection warning preference with the monitoring
      service (completed in Phase 9).

### Proposed Default Preferences

| Preference | Default |
|---|---|
| Application theme | Dark Mode |
| Connection warning | Enabled |
| IN sound | Android system default alarm tone |
| TP sound | Android system default alarm tone |
| Monitoring | Automatically started |

The defaults above reflect Phase 9 implementation; IN and TP can
be assigned distinct custom tones. Bundled audio is fallback-only.

### Acceptance Criteria

- Preferences persist after application closure.
- Preferences persist after application relaunch.
- IN and TP sound preferences are independent.
- Changing appearance does not interrupt monitoring.
- Connection warning preferences affect only
  connection warning playback.

## 8. Phase 4 — Compose Design System

### Objective

Create the centralized visual foundation for all screens.

### Dependencies

- Phase 3 completed.

### Tasks

- [x] Create UI package structure.
- [x] Define Dark Mode color palette.
- [x] Define Light Mode color palette.
- [x] Define semantic colors.
- [x] Configure Material 3 themes.
- [x] Define typography.
- [x] Define spacing and dimensions.
- [x] Configure component shapes.
- [x] Integrate system bar appearance.
- [x] Implement theme switching.
- [x] Create theme previews.
- [x] Validate text contrast and accessibility.

### Proposed Files

ui/theme/
  Color.kt
  Theme.kt
  Type.kt
  Dimensions.kt

### Acceptance Criteria

- Both themes render correctly.
- Components consume centralized theme values.
- Theme changes update the entire interface.
- Approved visual identity is preserved.
- System font scaling is supported.
- Monitoring remains unaffected by theme changes.

## 9. Phase 5 — Reusable UI Components

### Objective

Build the reusable Compose components required
by the approved screens.

### Dependencies

- Phase 4 completed.

### Tasks

- [x] InstrumentCard.
- [x] AlarmTypeBadge.
- [x] MarketIcon.
- [x] DerivSwitch (finalized in Phase 7).
- [x] AlarmCard.
- [x] ConnectionStatusCard.
- [x] AlarmSummaryCard (implemented in Phase 7).
- [x] PrimaryButton.
- [x] SectionHeader.
- [x] SettingsItem (implemented in Phase 7).
- [x] SettingsSwitchItem (implemented in Phase 7).
- [x] AppBottomBar (implemented in Phase 6).
- [x] TriggeredAlarmCard (completed in Phase 9).
- [x] EmptyState.
- [x] Deletion confirmation using Material 3 AlertDialog (Phase 7;
      retained for the edit form, not swipe deletion, in Phase 10).
- [x] Dark Mode component previews.
- [x] Light Mode component previews.

### Acceptance Criteria

- Components are reusable.
- Components receive data through parameters.
- Components expose user actions through callbacks.
- Components do not directly manage network connections.
- Components do not directly manage alarm persistence.
- Components support both themes.
- Components match the approved visual prototypes.

## 10. Phase 6 — Application Navigation

### Objective

Implement the application navigation structure.

### Dependencies

- Phase 5 completed.

### Primary Destinations

- Home.
- Alarms.
- Settings.

### Secondary Destinations

- New Alarm.
- Edit Alarm.
- Triggered Alarm.
- Sound Selection.

### Tasks

- [x] Review navigation dependencies.
- [x] Configure navigation framework.
- [x] Define application destinations.
- [x] Implement navigation host.
- [x] Implement bottom navigation.
- [x] Implement secondary navigation.
- [x] Implement back navigation.
- [x] Support instrument identifiers.
- [x] Support alarm identifiers.
- [x] Preserve navigation state.
- [x] Define triggered alarm presentation flow (runtime integration in Phase 9).

### Acceptance Criteria

- All primary destinations are accessible.
- Secondary destinations receive correct parameters.
- Back navigation behaves consistently.
- Navigation does not restart the monitoring service.
- Triggered alarm presentation can take priority.
- Theme changes preserve navigation state.

## 11. Phase 7 — Screen Implementation

### Objective

Implement all approved application screens
using reusable Compose components.

### Dependencies

- Phase 6 completed.

### 11.1. Home Screen

- [x] Application header.
- [x] Settings shortcut.
- [x] Global monitoring status.
- [x] Four instrument cards.
- [x] Two-column instrument grid.
- [x] Active alarm counters.
- [x] My Alarms section.
- [x] New alarm action (historical Phase 7 milestone; removed from
      Home in Phase 10).
- [x] Bottom navigation.
- [x] Empty alarm state.
- [x] Dark and Light Mode previews.

### 11.2. Alarm Form Screen

- [x] Instrument selection.
- [x] IN and TP selection cards.
- [x] Target price input.
- [x] Automatic direction presentation.
- [x] Trigger condition description.
- [x] Input validation.
- [x] Immediate-trigger warning.
- [x] Creation mode.
- [x] Editing mode.
- [x] Existing alarm value loading.
- [x] Instrument preselection.

### 11.3. Alarm Management Screen

- [x] Total alarm counter.
- [x] Active alarm counter.
- [x] Triggered alarm counter.
- [x] Instrument filter.
- [x] Status filters.
- [x] Combined filtering.
- [x] Alarm list.
- [x] Activation switches.
- [x] Edit and delete contextual actions (historical Phase 7 milestone;
      replaced by direct card edit and swipe deletion in Phase 10).
- [x] Deletion confirmation (retained only on edit-form deletion in Phase 10).
- [x] New alarm actions.
- [x] Empty filtered state.

### 11.4. Instrument-Based Navigation

- [x] Open Alarms from instrument cards with instrument preselected.
- [x] Reset filters from the Alarms tab and View All action.
- [x] Remove the dedicated Instrument Detail screen from scope.

Price charts shall not be implemented.

### 11.5. Settings Screen

- [x] Appearance section.
- [x] Dark Mode switch.
- [x] IN sound configuration.
- [x] TP sound configuration.
- [x] Monitoring service status.
- [x] Connection warning switch.
- [x] Battery optimization status.
- [x] Application information.
- [x] Version display (provisional at this milestone; replaced by actual build metadata in 40.1.2).

### 11.6. Triggered Alarm Screen

Deferred from Phase 7 and implemented in Phase 9, including structured
trigger records, actual timestamps, global stop action and locked-screen
presentation. The stop confirmation screen was excluded from final scope.
Phase 10 introduced the IN/TP session-specific accent.

### 11.7. Supporting Screens and Integration

- [x] Sound selection interface using simulated state.
- [x] Shared demonstration state and navigation integration.
- [x] Reusable DerivSwitch component.
- [x] Newest-first alarm ordering and position preservation.
- [x] Manual interface validation.
- [x] Automated regression testing.

### 11.8. Validation and Closure

| Test category | Passed |
|---|---:|
| Domain unit tests | 48 |
| Instrumented storage and settings tests | 34 |
| Total | 82 |

Results are based on the developer's reported validation.
At the Phase 7 milestone, the Compose interface used DemoAppState
through NavigationPreviewActivity. Live integration followed in Phase 8.

- [x] Screen implementation and regression validation.
- [x] Update and review the three specification documents.
- [x] Commit and push Phase 7 to develop.
- [x] Verify clean working tree.

Phase 7 closure was reported complete by the developer.

### Acceptance Criteria

- All Phase 7 screens are implemented with simulated state.
- Screens match the approved visual references.
- Both themes are supported.
- User interactions are represented correctly.
- Empty and disconnected states are handled.
- Layouts support different screen sizes.
- Preview data remains independent of live monitoring.

## 12. Phase 8 — Service and UI Integration

### Objective

Connect the Compose interface to the existing
monitoring service and domain logic.

### Dependencies

- Phase 7 completed.

### Tasks

- [x] Review current service binding.
- [x] Define observable application UI state (AppUiState).
- [x] Implement AppViewModel with StateFlow and service callbacks.
- [x] Define instrument monitoring state and alarm list state.
- [x] Expose current sound playback and sounding alarm descriptions.
- [x] Connect live instrument prices and aggregate instrument health.
- [x] Connect global monitoring status.
- [x] Connect alarm creation, editing, deletion and activation.
- [x] Connect alarm reactivation.
- [x] Connect persistent user preferences to Compose.
- [x] Integrate native sound picker and battery settings access.
- [x] Connect global stop sound action through a provisional dialog.
- [x] Migrate MainActivity to the Compose interface.
- [x] Replace demonstration navigation with live AppNavHost and AppScaffold.
- [x] Remove obsolete programmatic UI code.
- [x] Remove demonstration activity and state (developer-reported cleanup).
- [ ] Validate post-cleanup compilation, installation and obsolete references.
- [ ] Verify state preservation during activity recreation.
- [ ] Profile recomposition and verify stale-price presentation.
- [ ] Rerun and confirm automated regression tests.
- [x] Review updated documentation, commit and push to develop
      (Phase 8 closure subsequently confirmed by the developer).
- [x] Git closure subsequently confirmed by the developer.

The unchecked technical items above were not separately evidenced at
this historical milestone; later regression results are recorded below.

Structured alarm session state, per-type playback and application of
the connection warning preference to the service are deferred to
Phase 9. Aggregate health is integrated; individual stale-price
handling requires further verification.

### Validation and Closure

| Functional test group | Reported passed |
|---|---:|
| Prices and connectivity | 5/5 |
| Alarm management | 9/9 |
| Preferences | 9/9 |
| Alarm triggering | 7/7 |
| Background monitoring | 5/5 |
| Total | 35/35 |

The developer reported all functional checks passed before final
cleanup. The device-specific test breakdown was not supplied.
The Phase 7 automated baseline is 48 unit and 34 instrumented tests;
Phase 8 rerun results have not been separately confirmed.

Known follow-up items include activity recreation and sound picker
callback recovery, custom URI access after reboot, stale-price
handling, and the provisional Settings version label. Extended
physical-device and overnight monitoring remain Phase 10 tasks.

### Architecture Principles

The foreground service shall remain responsible for:

- WebSocket connection.
- Price monitoring.
- Alarm evaluation.
- Monitoring health.
- Alarm sound playback.

The UI shall remain responsible for:

- State presentation.
- Navigation.
- User interactions.
- Configuration forms.
- Visual feedback.

The UI shall not become the source of truth
for alarm evaluation or monitoring state.

### Acceptance Criteria

- Live prices appear correctly in Compose.
- All alarm management operations work.
- Alarm changes propagate across screens.
- Monitoring continues when the UI is closed.
- Navigation does not duplicate WebSocket connections.
- Activity recreation does not interrupt monitoring.
- No duplicate alarm controllers are created.

## 13. Phase 9 — Audio and Alarm Presentation

### Objective

Implement the approved audio configuration
and triggered alarm experience.

### Dependencies

- Phase 8 completed.

### Tasks

- [x] Review AlarmManager and apply independent IN/TP sound preferences.
- [x] Support system default and custom device alarm tones with explicit saving.
- [x] Retain bundled and system fallback sources; validate audio failure handling.
- [x] Apply connection warning preference and 120-second warning intervals.
- [x] Use Android alarm volume and continuous playback.
- [x] Implement structured trigger records and actual timestamps.
- [x] Implement TriggeredAlarmCard and TriggeredAlarmScreen.
- [x] Implement simultaneous sessions, first-trigger sound priority and global stop.
- [x] Separate monitoring and alarm notifications and integrate stop action.
- [x] Check full-screen eligibility and implement AlarmActivity and notification fallback.
- [x] Coordinate MainActivity and AlarmActivity to avoid duplicate presentations.
- [x] Validate lock-screen behavior in emulator and Pixel 8a (developer reported).
- [x] Update minimalist adaptive and monochrome launcher icon.
- [x] Remove obsolete alarm descriptions, placeholder navigation and legacy icon resources.
- [x] Complete regression and post-cleanup installation (developer reported).
- [x] Commit documentation and implementation to develop; push and verify closure
      (subsequently confirmed by the developer).

Scope decisions: both alarm types initially use the system default tone; distinct tones are user-configurable. Bundled audio is fallback-only. No stop confirmation screen or additional full-screen permission settings are required. Persisted custom URI access after reboot and systematic Do Not Disturb testing were follow-up items at this milestone. See Phase 11 for later focused Pixel results.

### Validation and Closure

| Test group | Expected count | Status |
|---|---:|---|
| Unit tests | 48 | Developer reported regression successful |
| Storage instrumentation | 17 | Developer reported regression successful |
| Settings instrumentation | 19 | Developer reported regression successful |
| Total | 84 | Raw reports not supplied |
| Activity coordination | 10 | 10/10 confirmed |
| Emulator lock-screen checks | 15 | 15/15 confirmed |
| Pixel 8a lock-screen behavior | — | Developer reported successful |
| Initial cleanup checks | 10 | 10/10 confirmed |

Phase 9 implementation and Git closure were reported complete. Extended stability is not established by these results.

### Simultaneous Alarm Rules

When a price alarm is already sounding:

- Additional triggered alarms shall be registered.
- Their details shall be added to the active session.
- The first alarm sound shall continue playing.
- Sounds shall not overlap.
- One global stop action shall silence the session.
- Phase 10 additionally uses the first triggered alarm's IN/TP type
  for the session accent. No additional mixed-session policy is needed.

### Acceptance Criteria

- IN and TP sounds can be distinguished.
- Selected sounds persist after relaunch.
- Alarm sounds continue until manually stopped.
- Multiple triggered alarms appear correctly.
- Sound playback does not overlap.
- Stopping sound does not stop monitoring.
- Notification controls work correctly.
- Locked-screen behavior is validated on
  the physical device where supported.

## 14. Phase 10 — Testing and Stabilization

### Objective

Validate the complete application before release and refine daily-use
interactions based on feedback from practical usage. This phase includes
40.0 UX refinement, consolidation and feature branch integration.

### Dependencies

- Phase 9 Git closure completed.

The developer reported stable use in different everyday scenarios on
Pixel 8a. The project-specific regression suite and the UX validation
rounds have passed as reported in Section 14.7. The checklists below
retain the detailed planned validation categories; an unchecked item
means dedicated evidence was not separately recorded, not necessarily
a known defect or an unimplemented feature. Controlled endurance and
other unresolved technical checks are recorded in Phase 11. The developer accepted continued follow-up for duration/battery checks while release preparation proceeds.

### 14.1. Domain Testing

- [x] Newest-first ordering and position preservation (project JVM suite).
- [x] All eight automatic direction combinations (project JVM suite).
- [x] Exact target price conditions (project JVM suite).
- [x] Ascending and descending threshold conditions (project JVM suite).
- [x] Invalid target and received prices (project JVM suite).
- [x] Independent alarm behavior and multiple alarms per instrument.
- [x] Alarm editing, deletion and reactivation.
- [x] Alarm persistence (storage instrumentation suite).
- [x] Automatic TP generation, offset and direction for all four instruments.
- [x] Generated TP persistence, independence, next-tick evaluation,
      invalid target handling, repeated-tick protection and rearming.
- [ ] Separate end-to-end migration check from an installed older build
      for the final release (storage regression alone is not a full upgrade test).

Project-specific automated tests were reported successful; individual
source tests are present in the reviewed snapshot. See Section 14.7.

### 14.2. UI Testing

- [x] Home screen and alarm management interaction refinements.
- [ ] Instrument-card navigation and filter reset.
- [x] Creation access from Alarms; direct edit from shared AlarmCard.
- [x] Edit form save reactivation and balanced actions.
- [x] Bidirectional swipe deletion; edit-form confirmation retained.
- [ ] Settings screen.
- [x] Triggered alarm screen session-specific IN/TP accent.
- [ ] Instrument filtering.
- [ ] Status filtering.
- [ ] Combined filtering.
- [ ] Empty states.
- [ ] Dark Mode.
- [ ] Light Mode.
- [ ] Theme persistence.
- [x] Immediate application navigation transitions (targeted UX validation).
- [ ] Separate navigation state restoration check.
- [ ] Font scaling.
- [ ] Small-screen layouts.

### 14.3. Connectivity Testing

- [x] Initial WebSocket connection (40.1.6.1 Pixel).
- [x] Four instrument subscriptions (40.1.6.1 Pixel).
- [ ] Heartbeat operation.
- [x] Network interruption (40.1.6.1 Pixel: Wi-Fi off/on and Wi-Fi/mobile transition).
- [x] Automatic reconnection (40.1.6.1 Pixel).
- [ ] Instrument resubscription.
- [ ] Stale price detection.
- [ ] Watchdog recovery.
- [ ] Monitoring notification updates.
- [x] Connection warning playback (40.1.6.1 Pixel).
- [ ] Connection warning preference.
- [ ] Recovery after prolonged disconnection.

### 14.4. Audio Testing

- [x] IN alarm playback (40.1.6.1 Pixel).
- [x] TP alarm playback (40.1.6.1 Pixel).
- [x] Custom sound selection/playback (40.1.6.1 Pixel).
- [ ] Bundled sound fallback.
- [ ] Continuous playback.
- [ ] Multiple simultaneous alarms.
- [ ] First-triggered sound priority.
- [ ] Global stop action.
- [x] Notification stop action (40.1.6.1 Pixel).
- [ ] System alarm volume handling.
- [ ] Zero alarm volume behavior.
- [ ] Do Not Disturb behavior.
- [ ] Audio playback failure handling.

### 14.5. Background Testing

- [x] Application minimized (40.1.6.1 Pixel).
- [x] Screen turned off / device locked (40.1.6.1 Pixel).
- [x] Device locked (40.1.6.1 Pixel).
- [x] Application removed from recent apps (40.1.6.1 Pixel).
- [ ] Activity recreation.
- [ ] Service restart.
- [ ] Android Doze mode.
- [ ] Wake lock renewal.
- [ ] Battery optimization handling.
- [x] Locked-screen IN/TP alarm presentation (40.1.6.1 Pixel).
- [ ] Notification fallback specifically when full-screen presentation is denied.

Custom sound URI access and alarm persistence after reboot and reopening were reported successful on Pixel 8a (40.1.6.1). Systematic Do Not Disturb, activity recreation and sound picker recovery remain separate follow-up checks.

### 14.6. Extended Stability Testing

| Test | Target Duration |
|---|---|
| Initial stability test | 30 minutes |
| Intermediate stability test | 2 hours |
| Overnight monitoring test | 8 hours |
| Extended endurance test | 24 hours |

During extended testing, record:

- Connection interruptions.
- Reconnection attempts.
- Watchdog recovery events.
- Instrument price freshness.
- Triggered alarm behavior.
- Battery consumption.
- Unexpected service termination.
- Application crashes.
- Memory usage observations.

### 14.7. UX Refinement — 40.0

#### Approved scope

- Remove the New Alarm action from Home; keep creation in Alarms.
- Replace the three-dot menu with direct tap-to-edit on alarm cards.
- Provide Eliminar and Guardar in the edit form; successful save
  automatically reactivates and clears triggered status.
- Create an independent active TP when an IN triggers, with a fixed
  10-unit offset from the IN target (+10 Boom; -10 Crash).
- Use a green success accent for TP alarm sessions and a rose/red
  danger accent for IN sessions, including the indicator, title and
  global stop button.
- Enable bidirectional swipe-to-delete without confirmation in Home
  and Alarms; keep edit-form deletion confirmation.
- Match the form action sizes and disable animated NavHost transitions.

No special mixed IN/TP session handling is required. Dynamic addition
of instruments has been deferred as a future enhancement, tentatively
for a later v1.1.0 scope discussion, not a committed release schedule.

#### Implementation and validation milestones

| Step | Scope | Status |
|---|---|---|
| 40.0.2 | Initial UX refinement preparation | 10/10 reported checks |
| 40.0.3.1 | Alarm management refinement | 9/9 reported checks |
| 40.0.3.2 | Alarm management refinement | 12/12 reported checks |
| 40.0.3.3 | Alarm management refinement | 14/14 reported checks |
| 40.0.3.4 | Alarm management refinement | 12/12 reported checks |
| 40.0.4 | Automatic TP generation | 64/64 JVM, 16/16 emulator, 10/10 Pixel 8a |
| 40.0.5 | Triggered alarm presentation | 15/15 reported checks |
| 40.0.6 | Full regression | 100/100 automated, 27/27 emulator, 16/16 Pixel 8a |
| 40.0.6.1.1 | Bidirectional swipe deletion | 17/17 reported checks |
| 40.0.6.1.2 | Form action unification | 10/10 reported checks |
| 40.0.6.1.3 | Navigation transitions | 11/11 reported checks |
| 40.0.6.1.4 | Final focused regression | 100/100 automated, 20/20 emulator, 12/12 Pixel 8a |
| 40.0.7 | Consolidation and documentation | Documentation and feature commit/push reported; subsequent release-review snapshot includes UX changes |

#### Automated regression composition

| Test suite | Tests | Reported passed in final round |
|---|---:|---:|
| MarketSymbol, PriceAlarm and PriceAlarmController JVM tests | 64 | 64 |
| PriceAlarmStorage instrumented tests | 17 | 17 |
| SettingsRepository instrumented tests | 19 | 19 |
| Total project-specific automated tests | 100 | 100 |

Example tests are excluded. The 64 JVM tests include 7 MarketSymbol,
16 PriceAlarm and 41 PriceAlarmController tests, as counted in the
reviewed source. The full 40.0.6 regression totals 143/143 reported
checks. The subsequent 40.0.6.1.4 round totals 132/132 reported checks
(100 automated, 20 emulator, 12 physical device). These are two
separate rounds; they must not be added as unique test cases.

All execution results are based on the developer's reported checks.
Raw reports were not supplied, and no Gradle tests were independently
executed during the documentation review. Source inspection confirmed
the relevant implementation and project test counts.

### 14.8. Consolidation and Git Closure — 40.0.7

- [x] Review the final UX source snapshot and developer-reported regression.
- [x] Record the confirmed scope, test counts and remaining limitations.
- [x] Prepare corrected functional requirements, UI specification and roadmap.
- [x] Replace and review the three documents in the project docs directory.
- [x] Review final Git diff and run git diff --check.
- [x] Stage intended source, tests and documentation.
- [x] Commit and push feature/ux-refinement.
- [ ] Independently verify integration into develop and remote state.
- [x] Developer reported a clean working tree on fix/release-hardening.

The developer supplied commit 1a2e8b8 (13 files), push of
feature/ux-refinement, and clean tracked working tree. The later
release-review export (Git archive comment d8db81dcf9342859154a0ff24e8e8834a191cb9a)
contains the UX changes and consolidated documentation. The
developer then reported a clean fix/release-hardening branch.
Remote merge state was not independently checked; verify branch
history before final integration/release.

### Test Environments

- Android Studio emulator.
- Google Pixel 8a physical device.

Additional Android devices may be tested when available.

### Acceptance Criteria

- Critical functional tests pass.
- No unresolved critical defects remain.
- No known regression from v0.1.0 remains.
- Alarm triggering is validated on the physical device.
- Focused UX validation and consolidation are complete.
- Overnight monitoring and battery consumption are evaluated, or any
  deferred checks and residual limitations are explicitly accepted before release.
- Android limitations are documented.
- Feature branch changes are integrated into develop.

Practical daily use and reported regressions do not prove completion of
controlled 30-minute, 2-hour, overnight or 24-hour tests. No such
controlled-duration results or measured battery consumption are claimed.

## 15. Phase 11 — Release Preparation

### Objective

Prepare the stable v1.0.0 version for private APK distribution.

### Dependencies

- Phase 10 functional validation and UX consolidation reported complete; verify Git integration before release.

### Tasks

- [x] Review all functional requirements.
- [x] Review visual specifications.
- [x] Review unresolved issues; developer agreed to defer extended
      duration/battery checks to continued usage, and stale quotation
      UI changes to a future update.
- [ ] Record remaining systematic Do Not Disturb, other device,
      and upgrade/release validation results or explicit disposition.
- [x] Remove unused PriceSimulator (40.1.5).
- [x] Review debug logging (40.1.5).
- [x] Review application permissions (40.1.3).
- [x] Review dependency configuration; OkHttp 4.12.1 resolution confirmed.
- [x] Review repository contents in release-review snapshot.
- [x] Set versionName to 1.0.0 and derive Settings label from BuildConfig.
- [x] Increment versionCode to 2.
- [x] Prepare updated README.md.
- [x] Prepare CHANGELOG.md (unreleased v1.0.0 entry).
- [ ] Apply and review final consolidated documentation in local repository.
- [x] Run Debug and unsigned Release builds and automated checks
      (developer-reported, consolidated 40.1.5 package).
- [x] Focused Pixel 8a functional validation (40.1.6.1; 15/15).
- [ ] Commit/push fix/release-hardening and integrate into develop
      after reviewing the final diff.
- [ ] Configure and securely retain the release signing key; do not commit secrets.
- [ ] Build and sign the release APK.
- [ ] Validate installation/update and release behavior on Pixel 8a.
- [ ] Verify APK signing and version metadata; archive the approved APK.
- [ ] Confirm clean Git working tree.
- [ ] Merge develop into main.
- [ ] Create v1.0.0 Git tag.
- [ ] Push main and version tag to GitHub.

### 15.1. Release Hardening — 40.1

| Milestone | Scope | Status |
|---|---|---|
| 40.1.1 | Release source audit | Reviewed |
| 40.1.2 | Version metadata and dependency alignment | Developer confirmed |
| 40.1.3 | Android permissions | Reviewed; no additional in-app permission controls |
| 40.1.4 | Storage write-block handling | Consolidated implementation; developer confirmed validation |
| 40.1.5 | Cleanup, targeted logging and README | Developer confirmed builds and validation after package consolidation |
| 40.1.6.1 | Focused physical-device regression | 15/15 developer-reported Pixel 8a checks |
| 40.1.6.2 | Controlled duration, battery and remaining policy checks | Follow-up; user agreed to proceed without waiting for all durations |
| 40.1.7 | Final documentation and Git consolidation | Documents prepared; local application/review and Git closure pending |
| 40.2 | Signed release APK and physical-device validation | Pending |
| 40.3 | Stable branch, tag and private distribution | Pending |

Storage hardening (40.1.4) exposes known write-block state through
storage, controller, service, view model and UI. It rejects manual
create/edit/delete/toggle operations when writes are known to be
blocked. Existing backup/recovery rules remain in place; recovered
alarms may still trigger in memory and generated TP records in this
case are not persisted. Normal SharedPreferences.apply() behavior
remains asynchronous; no durable save acknowledgement or recovery
screen was introduced.

The 40.1.5 consolidated package supersedes the separate 40.1.4
and 40.1.5 ZIPs. It resolved a local controller/service mismatch
before the developer confirmed successful compilation and the
subsequent automated and functional validation. No change to the
existing watchdog, price threshold, or TP generation semantics.

#### 40.1.5 automated regression composition

| Project test suite | Count |
|---|---:|
| MarketSymbol JVM | 7 |
| PriceAlarm JVM | 16 |
| PriceAlarmController JVM | 46 |
| PriceAlarmStorage instrumented | 18 |
| SettingsRepository instrumented | 19 |
| Total project-specific | 106 |

69 JVM + 37 instrumented project tests, excluding the one example
test in each category. The six new storage-hardening tests include
five JVM tests and one instrumentation test. The developer confirmed
the requested build/test checks; raw Gradle reports were not provided.
The counts above were verified from the source snapshot and must not
be added to historical regression results as unique tests.

#### 40.1.6.1 focused Pixel 8a checks

| Check | Developer-reported result |
|---|---|
| All four instruments connected | Pass |
| Recovery after Wi-Fi disabled/re-enabled | Pass |
| Wi-Fi/mobile data transition | Pass |
| Audible connection warning | Pass |
| Monitoring recovered after reconnection | Pass |
| Monitoring while minimized | Pass |
| Monitoring while device locked | Pass |
| Monitoring after removal from recents | Pass |
| Locked-screen IN trigger | Pass |
| Locked-screen TP trigger | Pass |
| System alarm sound | Pass |
| Custom sound | Pass |
| Stop from notification | Pass |
| Alarm persistence after phone reboot | Pass |
| Custom sound after reboot and reopening app | Pass |

Total: 15/15 reported successful. This does not establish automatic
monitoring startup after reboot, behavior after Android force-stop,
other hardware behavior, or signed-release installation.

#### 40.1.6.2 deferred controlled checks

| Duration / check | Recorded status |
|---|---|
| 30 minutes | No controlled result supplied; follow-up |
| 2 hours | No controlled result supplied; follow-up |
| 8 hours overnight | No controlled result supplied; follow-up |
| 24 hours | Optional extended test; no result supplied |
| Measured battery use | Follow-up |
| Systematic Do Not Disturb | Follow-up |

The developer reported stable everyday use and explicitly agreed
to continue duration/battery checks during ordinary usage, without
blocking documentation work. No unperformed check is reported
as passed. The final release should record any outstanding
limitations and their disposition. Additional stale displayed
quotation handling was explicitly deferred; the current watchdog
remains unchanged. Persisted active audio sessions across process
death, durable confirmation of storage writes, and dynamic
instrument selection are not included in this release.

### Acceptance Criteria

- Release builds compile successfully.
- Release application works on the physical device.
- Documentation reflects implemented functionality.
- Stable main branch contains the approved release.
- v1.0.0 tag is available on GitHub.
- Signed v1.0.0 APK is available for private installation.

Publishing to an application store is not required
for completion of this roadmap.

## 16. Git Workflow

### Branch Strategy

main:

- Stable versions only.
- Tested and approved functionality.
- Release tags.

develop:

- Active development.
- Incremental implementation.
- Integration and testing.

Feature branches may be introduced for isolated work. The UX branch
feature/ux-refinement has been committed and pushed as reported.
The release preparation branch is fix/release-hardening. Review
and verify integration into develop, then keep main unchanged
until the signed stable release is validated and approved.

### Commit Convention

Use descriptive Conventional Commit messages.

Examples:

docs: consolidate functional and UI specifications for v1.0.0

feat: implement IN and TP alarm types

feat: add automatic alarm direction rules

feat: implement persistent application settings

feat: configure dark and light Compose themes

feat: implement alarm management screen

fix: preserve monitoring during activity recreation

test: validate alarm direction combinations

refactor: remove obsolete activity UI

### Commit Strategy

- Commit completed logical changes.
- Avoid combining unrelated modifications.
- Compile before committing implementation changes.
- Push validated milestones to develop.
- Keep main unchanged until release approval.

## 17. Risk Management

| Risk | Mitigation |
|---|---|
| Existing alarm data loss | Backward-compatible migration, backup protection, refusal of known write-blocked manual mutations and testing; asynchronous durability is not guaranteed |
| Monitoring regression | Preserve service ownership and test incrementally; prolonged duration and battery follow-up |
| Stale displayed quotations | Existing watchdog/reconnection retained; extra UI/form handling deferred |
| Duplicate WebSocket connections | Maintain a single monitoring service |
| Incorrect alarm direction | Centralized rules and unit tests |
| Duplicate alarm triggering or generated TP | Persist trigger state and generated TP together; evaluate generated TP only on later ticks |
| Accidental swipe deletion | Bidirectional gesture threshold; incomplete swipes settle back; explicit confirmation remains in edit form |
| Sound playback failure | Maintain fallback audio sources |
| Inaccessible custom sound | Validate persisted access and fallback |
| Overlapping alarm sounds | Single active playback session |
| Android background restrictions | Foreground service and device validation |
| Full-screen intent restrictions | Permission checks and notification fallback |
| Excessive battery consumption | Extended physical-device testing |
| UI performance degradation | Observable state and controlled recomposition |
| Theme inconsistency | Centralized design system |

## 18. Definition of Done

A development task shall be considered complete when:

- The implementation satisfies its requirements.
- The project compiles successfully.
- Relevant tests pass.
- Existing functionality remains operational.
- Temporary testing code is removed.
- Known limitations are documented.
- Code is committed to the development branch.

A phase shall be considered complete when:

- All required tasks are completed.
- Acceptance criteria are satisfied.
- Relevant regression tests pass.
- The implementation is committed and pushed.
- Remaining limitations are explicitly documented.

## 19. Release Scope

Version v1.0.0 shall include:

- Modern Compose-based interface.
- Material 3 design system.
- Dark Mode and Light Mode.
- IN and TP alarm types.
- Automatic alarm direction.
- Direct tap-to-edit and automatic reactivation on save.
- Bidirectional swipe-to-delete and confirmed form deletion.
- Unified edit-form action sizing and immediate NavHost navigation.
- Fixed-offset automatic TP generation on IN trigger.
- Centralized alarm management with creation only in Alarms.
- Instrument-based alarm filtering.
- Persistent application preferences.
- Independent alarm sounds.
- Improved triggered alarm presentation with IN/TP-specific session accents.
- Existing background monitoring capabilities.
- Real application version metadata, known storage write-block
  feedback, and release-oriented logging cleanup.

The following remain outside the release scope:

- Automated trading.
- Trading execution.
- Trading signals.
- Technical analysis tools.
- Price charts.
- Persistent IN/TP linking, cascading modifications or deletion.
- Configurable automatic TP offset.
- Dynamic instrument catalog, additional user-selected instruments and
  dynamic subscription management (future scope).
- Alarm duplication.
- Dedicated instrument detail screen.
- In-app alarm volume and dedicated sound testing controls.
- Mandatory application store publication.
- Additional stale displayed quotation safeguards, durable storage write acknowledgement, interactive data repair, and persisted sounding sessions across process death.

## 20. Roadmap Maintenance

This roadmap is a living development document.

Task statuses shall be updated as implementation
progresses.

Technical decisions may evolve when justified by
testing, compatibility requirements or maintainability.

Changes affecting approved functional behavior
or visual design shall be reviewed before implementation.

Last consolidation: 2026-12-19, covering UX consolidation, release hardening, focused Pixel 8a validation and deferred checks. The stable release remains pending until signing, release validation and Git closure.
