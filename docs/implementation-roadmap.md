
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
| Status | Ready for implementation |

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
- [x] Approve instrument detail screen.
- [x] Approve Settings screen.
- [x] Approve Dark Mode and Light Mode.
- [x] Approve independent alarm sounds.
- [x] Approve triggered alarm screen.
- [x] Approve simultaneous alarm behavior.
- [x] Create functional requirements document.
- [x] Create UI design specification.
- [ ] Finalize implementation roadmap.
- [ ] Commit documentation.
- [ ] Push documentation to develop.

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

- [ ] Review existing domain classes.
- [ ] Create AlarmType enum.
- [ ] Define automatic direction rules.
- [ ] Update MarketSymbol.
- [ ] Update PriceAlarm.
- [ ] Review alarm status representation.
- [ ] Update PriceAlarmController.
- [ ] Implement alarm editing.
- [ ] Preserve independent alarm behavior.
- [ ] Update PriceAlarmStorage.
- [ ] Implement backward-compatible data migration.
- [ ] Update PriceMonitoringService interfaces.
- [ ] Preserve existing alarm triggering behavior.
- [ ] Implement domain unit tests.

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

- [ ] Define application settings model.
- [ ] Implement settings persistence.
- [ ] Define default preferences.
- [ ] Implement theme preference.
- [ ] Implement IN sound preference.
- [ ] Implement TP sound preference.
- [ ] Implement connection warning preference.
- [ ] Implement observable settings state.
- [ ] Validate preference persistence.
- [ ] Integrate connection warning preference
      with the monitoring service.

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

- [ ] Create UI package structure.
- [ ] Define Dark Mode color palette.
- [ ] Define Light Mode color palette.
- [ ] Define semantic colors.
- [ ] Configure Material 3 themes.
- [ ] Define typography.
- [ ] Define spacing and dimensions.
- [ ] Configure component shapes.
- [ ] Integrate system bar appearance.
- [ ] Implement theme switching.
- [ ] Create theme previews.
- [ ] Validate text contrast and accessibility.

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

- [ ] MarketCard.
- [ ] AlarmTypeBadge.
- [ ] DirectionIcon.
- [ ] AlarmStatusSwitch.
- [ ] AlarmCard.
- [ ] ConnectionStatusCard.
- [ ] SummaryCounterCard.
- [ ] PrimaryActionButton.
- [ ] SectionHeader.
- [ ] SettingsItem.
- [ ] SettingsSwitchItem.
- [ ] AppBottomNavigation.
- [ ] TriggeredAlarmCard.
- [ ] EmptyState.
- [ ] ConfirmationDialog.
- [ ] Dark Mode component previews.
- [ ] Light Mode component previews.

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

- Instrument Detail.
- New Alarm.
- Edit Alarm.
- Triggered Alarm.
- Sound Selection.
- Monitoring Details.

### Tasks

- [ ] Review navigation dependencies.
- [ ] Configure navigation framework.
- [ ] Define application destinations.
- [ ] Implement navigation host.
- [ ] Implement bottom navigation.
- [ ] Implement secondary navigation.
- [ ] Implement back navigation.
- [ ] Support instrument identifiers.
- [ ] Support alarm identifiers.
- [ ] Preserve navigation state.
- [ ] Define triggered alarm presentation flow.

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

- [ ] Application header.
- [ ] Settings shortcut.
- [ ] Global monitoring status.
- [ ] Four instrument cards.
- [ ] Two-column instrument grid.
- [ ] Active alarm counters.
- [ ] My Alarms section.
- [ ] New alarm action.
- [ ] Bottom navigation.
- [ ] Empty alarm state.
- [ ] Dark and Light Mode previews.

### 11.2. Alarm Form Screen

- [ ] Instrument selection.
- [ ] IN and TP selection cards.
- [ ] Target price input.
- [ ] Automatic direction presentation.
- [ ] Trigger condition description.
- [ ] Input validation.
- [ ] Immediate-trigger warning.
- [ ] Creation mode.
- [ ] Editing mode.
- [ ] Existing alarm value loading.
- [ ] Instrument preselection.

### 11.3. Alarm Management Screen

- [ ] Total alarm counter.
- [ ] Active alarm counter.
- [ ] Triggered alarm counter.
- [ ] Instrument filter.
- [ ] Status filters.
- [ ] Combined filtering.
- [ ] Alarm list.
- [ ] Activation switches.
- [ ] Edit action.
- [ ] Delete action.
- [ ] Deletion confirmation.
- [ ] New alarm actions.
- [ ] Empty filtered state.

### 11.4. Instrument Detail Screen

- [ ] Instrument header.
- [ ] Current price card.
- [ ] Individual monitoring status.
- [ ] Alarm counters.
- [ ] Instrument-specific alarm list.
- [ ] Alarm management actions.
- [ ] Preselected instrument creation flow.
- [ ] Back navigation.

Price charts shall not be implemented.

### 11.5. Settings Screen

- [ ] Appearance section.
- [ ] Dark Mode switch.
- [ ] IN sound configuration.
- [ ] TP sound configuration.
- [ ] Alarm volume configuration.
- [ ] Sound testing.
- [ ] Monitoring service status.
- [ ] Connection warning switch.
- [ ] Battery optimization status.
- [ ] Application information.
- [ ] Installed version display.

### 11.6. Triggered Alarm Screen

- [ ] Large alarm indicator.
- [ ] Triggered alarm heading.
- [ ] Instrument identification.
- [ ] IN and TP identification.
- [ ] Target price.
- [ ] Detected price.
- [ ] Trigger timestamp.
- [ ] Multiple triggered alarm cards.
- [ ] Global stop sound button.
- [ ] Silenced state feedback.
- [ ] Monitoring status indicator.

### 11.7. Supporting Screens

- [ ] Sound selection interface.
- [ ] Monitoring service details interface.

The detailed layouts of these supporting screens
shall be defined before implementation.

### Acceptance Criteria

- All approved screens are implemented.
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

- [ ] Review current service binding.
- [ ] Define observable application UI state.
- [ ] Define instrument monitoring state.
- [ ] Define alarm list state.
- [ ] Define triggered alarm session state.
- [ ] Connect live instrument prices.
- [ ] Connect global monitoring status.
- [ ] Connect individual instrument health.
- [ ] Connect alarm creation.
- [ ] Connect alarm editing.
- [ ] Connect alarm deletion.
- [ ] Connect alarm activation.
- [ ] Connect alarm reactivation.
- [ ] Connect user preferences.
- [ ] Connect global stop sound action.
- [ ] Preserve state during activity recreation.
- [ ] Prevent unnecessary recomposition.
- [ ] Migrate MainActivity to the Compose interface.
- [ ] Remove obsolete programmatic UI code
      after successful migration.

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

- [ ] Review existing AlarmManager implementation.
- [ ] Implement independent IN and TP sounds.
- [ ] Select distinct default alarm sounds.
- [ ] Implement bundled sound selection.
- [ ] Implement supported device sound selection.
- [ ] Validate persisted sound access.
- [ ] Preserve audio fallback behavior.
- [ ] Implement sound testing.
- [ ] Implement alarm volume access.
- [ ] Preserve continuous playback.
- [ ] Implement structured triggered alarm records.
- [ ] Record actual trigger timestamps.
- [ ] Implement simultaneous alarm sessions.
- [ ] Preserve first-triggered sound priority.
- [ ] Prevent overlapping sounds.
- [ ] Integrate triggered alarm screen.
- [ ] Integrate notification stop action.
- [ ] Evaluate full-screen intent availability.
- [ ] Implement supported locked-screen presentation.
- [ ] Implement notification fallback.
- [ ] Validate Do Not Disturb behavior.
- [ ] Validate audio playback failure handling.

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

- Phase 9 completed.

### 14.1. Domain Testing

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
- [ ] Instrument detail screen.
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
- [ ] Sound testing.
- [ ] Alarm volume handling.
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
- [ ] Update application versionName.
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
- Instrument detail screens.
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
- Mandatory application store publication.

## 20. Roadmap Maintenance

This roadmap is a living development document.

Task statuses shall be updated as implementation
progresses.

Technical decisions may evolve when justified by
testing, compatibility requirements or maintainability.

Changes affecting approved functional behavior
or visual design shall be reviewed before implementation.
