
# Deriv Price Alarm — Implementation Roadmap

| Property | Value |
|---|---|
| Project | Deriv Price Alarm |
| Baseline version | v0.1.0 |
| Target version | v0.2.0 |
| Development branch | develop |
| Stable branch | main |
| UI framework | Jetpack Compose |
| Design system | Material 3 |
| Status | Phase 9 implementation and regression validated; documentation and Git closure pending |

## 1. Objective

The objective of v0.2.0 is to transform the existing
functional application into a modern, maintainable,
and user-friendly Android price monitoring application.

The implementation shall preserve the monitoring
reliability established in v0.1.0 while introducing
the approved functional and visual improvements.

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
- [ ] Full-screen alarm presentation feasibility.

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
- IN and TP alarms remain independent.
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
- [ ] Integrate connection warning preference with the monitoring
      service (deferred to Phase 9).

### Proposed Default Preferences

| Preference | Default |
|---|---|
| Application theme | Dark Mode |
| Connection warning | Enabled |
| IN sound | Bundled alarm sound |
| TP sound | Distinct supported alarm tone |
| Monitoring | Automatically started |

The final default sounds shall be selected and tested
during audio implementation.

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
- [ ] TriggeredAlarmCard (deferred to Phase 9).
- [x] EmptyState.
- [x] Deletion confirmation using Material 3 AlertDialog (Phase 7).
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
- [x] New alarm action.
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
- [x] Edit action.
- [x] Delete action.
- [x] Deletion confirmation.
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
- [x] Installed version display.

### 11.6. Triggered Alarm Screen

Deferred to Phase 9, together with structured trigger records,
actual timestamps, global stop action, silenced feedback and
locked-screen presentation.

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
- [ ] Review updated documentation, commit and push to develop.
- [ ] Verify clean working tree.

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
- [ ] Commit documentation and implementation to develop; push and verify clean tree.

Scope decisions: both alarm types initially use the system default tone; distinct tones are user-configurable. Bundled audio is fallback-only. No stop confirmation screen or additional full-screen permission settings are required. Persisted custom URI access after reboot and systematic Do Not Disturb testing are deferred to Phase 10.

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

Phase 9 implementation is functionally complete; Git closure remains pending. Extended stability is not established.

### Simultaneous Alarm Rules

When a price alarm is already sounding:

- Additional triggered alarms shall be registered.
- Their details shall be added to the active session.
- The first alarm sound shall continue playing.
- Sounds shall not overlap.
- One global stop action shall silence the session.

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

Validate the complete application before release.

### Dependencies

- Phase 9 Git closure completed.

### 14.1. Domain Testing

- [ ] Newest-first ordering and position preservation.
- [ ] All eight automatic direction combinations.
- [ ] Exact target price conditions.
- [ ] Ascending threshold crossing.
- [ ] Descending threshold crossing.
- [ ] Invalid target prices.
- [ ] Independent alarm behavior.
- [ ] Multiple alarms per instrument.
- [ ] Alarm editing.
- [ ] Alarm deletion.
- [ ] Alarm reactivation.
- [ ] Alarm persistence.
- [ ] Existing alarm data migration.

### 14.2. UI Testing

- [ ] Home screen.
- [ ] Alarm management screen.
- [ ] Instrument-card navigation and filter reset.
- [ ] New alarm form.
- [ ] Edit alarm form.
- [ ] Settings screen.
- [ ] Triggered alarm screen.
- [ ] Instrument filtering.
- [ ] Status filtering.
- [ ] Combined filtering.
- [ ] Empty states.
- [ ] Dark Mode.
- [ ] Light Mode.
- [ ] Theme persistence.
- [ ] Navigation state.
- [ ] Font scaling.
- [ ] Small-screen layouts.

### 14.3. Connectivity Testing

- [ ] Initial WebSocket connection.
- [ ] Four instrument subscriptions.
- [ ] Heartbeat operation.
- [ ] Network interruption.
- [ ] Automatic reconnection.
- [ ] Instrument resubscription.
- [ ] Stale price detection.
- [ ] Watchdog recovery.
- [ ] Monitoring notification updates.
- [ ] Connection warning playback.
- [ ] Connection warning preference.
- [ ] Recovery after prolonged disconnection.

### 14.4. Audio Testing

- [ ] IN alarm playback.
- [ ] TP alarm playback.
- [ ] Custom sound selection.
- [ ] Bundled sound fallback.
- [ ] Continuous playback.
- [ ] Multiple simultaneous alarms.
- [ ] First-triggered sound priority.
- [ ] Global stop action.
- [ ] Notification stop action.
- [ ] System alarm volume handling.
- [ ] Zero alarm volume behavior.
- [ ] Do Not Disturb behavior.
- [ ] Audio playback failure handling.

### 14.5. Background Testing

- [ ] Application minimized.
- [ ] Screen turned off.
- [ ] Device locked.
- [ ] Application removed from recent apps.
- [ ] Activity recreation.
- [ ] Service restart.
- [ ] Android Doze mode.
- [ ] Wake lock renewal.
- [ ] Battery optimization handling.
- [ ] Locked-screen alarm presentation.
- [ ] Notification fallback.

Custom sound URI access after reboot, systematic Do Not Disturb behavior, activity recreation and sound picker recovery remain explicit follow-up checks.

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

### Test Environments

- Android Studio emulator.
- Google Pixel 8a physical device.

Additional Android devices may be tested when available.

### Acceptance Criteria

- Critical functional tests pass.
- No unresolved critical defects remain.
- No known regression from v0.1.0 remains.
- Alarm triggering is validated on the physical device.
- Overnight monitoring is tested.
- Battery consumption is evaluated.
- Android limitations are documented.

## 15. Phase 11 — Release Preparation

### Objective

Prepare and publish the stable v0.2.0 version.

### Dependencies

- Phase 10 completed.

### Tasks

- [ ] Review all functional requirements.
- [ ] Review visual specifications.
- [ ] Review unresolved issues.
- [ ] Remove temporary testing code.
- [ ] Review debug logging.
- [ ] Review application permissions.
- [ ] Review dependency configuration.
- [ ] Review repository contents.
- [ ] Update application versionName and derive the Settings version
      label from actual build metadata.
- [ ] Increment application versionCode.
- [ ] Update README.md.
- [ ] Create or update CHANGELOG.md.
- [ ] Run final debug build.
- [ ] Run final release build.
- [ ] Validate release build on physical device.
- [ ] Confirm clean Git working tree.
- [ ] Merge develop into main.
- [ ] Create v0.2.0 Git tag.
- [ ] Push main and version tag to GitHub.

### Acceptance Criteria

- Release builds compile successfully.
- Release application works on the physical device.
- Documentation reflects implemented functionality.
- Stable main branch contains the approved release.
- v0.2.0 tag is available on GitHub.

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

Feature branches may be introduced if development
complexity increases.

### Commit Convention

Use descriptive Conventional Commit messages.

Examples:

docs: add v0.2.0 functional and UI specifications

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
| Existing alarm data loss | Backward-compatible migration and testing |
| Monitoring regression | Preserve service ownership and test incrementally |
| Duplicate WebSocket connections | Maintain a single monitoring service |
| Incorrect alarm direction | Centralized rules and unit tests |
| Duplicate alarm triggering | Preserve controller state management |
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

Version v0.2.0 shall include:

- Modern Compose-based interface.
- Material 3 design system.
- Dark Mode and Light Mode.
- IN and TP alarm types.
- Automatic alarm direction.
- Alarm editing.
- Centralized alarm management.
- Instrument-based alarm filtering.
- Persistent application preferences.
- Independent alarm sounds.
- Improved triggered alarm presentation.
- Existing background monitoring capabilities.

The following remain outside the release scope:

- Automated trading.
- Trading execution.
- Trading signals.
- Technical analysis tools.
- Price charts.
- Automatic IN and TP linking.
- Alarm duplication.
- Dedicated instrument detail screen.
- In-app alarm volume and dedicated sound testing controls.
- Mandatory application store publication.

## 20. Roadmap Maintenance

This roadmap is a living development document.

Task statuses shall be updated as implementation
progresses.

Technical decisions may evolve when justified by
testing, compatibility requirements or maintainability.

Changes affecting approved functional behavior
or visual design shall be reviewed before implementation.
