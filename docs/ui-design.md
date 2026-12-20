# Deriv Price Alarm — UI/UX Design Specification

| Property | Value |
|---|---|
| Project | Deriv Price Alarm |
| Target version | v1.0.0 (planned stable release) |
| UI framework | Jetpack Compose |
| Design system | Material 3 |
| Default theme | Dark Mode |
| Status | v1.0.0 release candidate; hardening and focused Pixel validation reported successful; signing and Git closure pending |

## 1. Design Philosophy

Deriv Price Alarm follows a modern, minimalist visual
design inspired by financial monitoring dashboards.

The interface shall prioritize:

- Visual clarity.
- Fast access to information.
- Efficient alarm management.
- Consistent navigation.
- Immediate identification of alarm types.
- Minimal visual distractions.
- Accessibility during nighttime usage.

The application is a monitoring and alert management
tool, not a trading or technical analysis platform.

## 2. Design System

### 2.1. Dark Mode Color Palette

| Token | Hexadecimal | Usage |
|---|---|---|
| Background | #080E19 | Main screen background |
| Surface | #151E2D | Cards and containers |
| Primary | #2563EB | Primary actions |
| Primary Accent | #60A5FA | Selected navigation and IN labels |
| Success | #34D399 | Healthy status and ascending direction |
| Danger | #FB7185 | Descending direction and alerts |
| Error | #DC2626 | Destructive-action design reference; runtime alarm actions use semantic accents |
| Text Primary | #FFFFFF | Main text |
| Text Secondary | #94A3B8 | Supporting text |
| Text Muted | #64748B | Inactive information |
| Text Supporting | #CBD5E1 | Secondary headings |
| Border | #263244 | Dividers and borders |
| Icon Background | #223047 | Icon containers |
| Connection Background | #10271F | Healthy connection card |
| Connection Text | #94B9A9 | Connection description |
| Entry Background | #1E3A5F | IN label background |
| Take Profit Background | #123B32 | TP label background |
| Active Switch | #2563EB | Checked switches |
| Inactive Switch | #94A3B8 | Unchecked thumb and border |
| Triggered Background | #351B29 | Historical IN indicator design reference |
| Triggered Icon Background | #502337 | Historical IN icon design reference |

### 2.2. Light Mode Color Palette

| Token | Hexadecimal | Usage |
|---|---|---|
| Background | #F1F5F9 | Main screen background |
| Surface | #FFFFFF | Cards and containers |
| Primary | #2563EB | Primary actions |
| Primary Accent | #2563EB | Selected navigation and IN labels |
| Success | #15803D | Healthy status and ascending direction |
| Danger | #E11D48 | Descending direction and alerts |
| Error | #DC2626 | Destructive-action design reference; runtime alarm actions use semantic accents |
| Text Primary | #0F172A | Main text |
| Text Secondary | #64748B | Supporting text |
| Text Supporting | #475569 | Secondary headings |
| Border | #E2E8F0 | Dividers and borders |
| Icon Background | #F1F5F9 | Icon containers |
| Connection Background | #DCFCE7 | Healthy connection card |
| Connection Text | #166534 | Connection description |
| Entry Background | #DBEAFE | IN label background |
| Take Profit Background | #DCFCE7 | TP label background |
| Active Switch | #2563EB | Checked switches |
| Inactive Switch | #64748B | Unchecked thumb and border |
| Triggered Background | #FFE4E6 | Historical IN indicator design reference |
| Triggered Icon Background | #FECDD3 | Historical IN icon design reference |

### 2.3. Semantic Colors

Colors shall communicate consistent meanings throughout
the application.

- Blue: primary actions and IN alarm identification.
- Green: healthy monitoring, TP identification,
  active alarm counts and ascending price conditions.
- Rose/danger: descending conditions, triggered card status, destructive
  operations and IN session presentation.
- Green/success: TP session indicator, title and global stop action.
- Amber: audio failure and warning feedback (unchanged).
- Gray: inactive states and secondary information.

Color shall not be the only indicator of an alarm's
type, direction or status.

Text labels and icons shall provide additional context.

### 2.4. Typography

The application shall use the default Android system
font through Material 3 typography.

| Element | Font Size | Weight |
|---|---|---|
| Screen title | 24sp | Bold |
| Application title | 22sp | Bold |
| Section title | 16sp | SemiBold |
| Instrument price | 20sp | Bold |
| Triggered price | 28sp | Bold |
| Card title | 14sp | Medium |
| Primary button | 16sp | Medium |
| Supporting text | 12sp | Normal |
| Alarm type label | 11sp | Medium |
| Navigation label | 12sp | Medium |

Prices should use tabular numerals where supported
to minimize visual movement during price updates.

Typography shall respect Android font scaling.

### 2.5. Spacing System

The layout shall follow a consistent spacing system
based on multiples of 4dp.

| Token | Value |
|---|---|
| Extra small | 4dp |
| Small | 8dp |
| Medium | 12dp |
| Standard | 16dp |
| Large | 24dp |
| Extra large | 32dp |

### 2.6. Component Dimensions

| Component | Value |
|---|---|
| Screen horizontal padding | 16dp |
| Standard card padding | 12dp |
| Large card padding | 16dp |
| Standard card corner radius | 12dp |
| Large card corner radius | 16dp |
| Icon container corner radius | 8dp |
| Primary button corner radius | 12dp |
| Primary button minimum height | 48dp |
| Standard icon size | 24dp |
| Alarm icon container | 36-40dp |
| Minimum interactive touch target | 48dp |

Visual dimensions may be adjusted during implementation
to accommodate different screen sizes and accessibility
requirements without changing the approved visual identity.

### 2.7. Iconography

Icons shall follow a consistent outlined visual style.

| Element | Icon Concept |
|---|---|
| Home | Dashboard |
| Alarms | Bell |
| Settings | Gear |
| Boom instrument | Trending up |
| Crash instrument | Trending down |
| Ascending alarm | Arrow up-right |
| Descending alarm | Arrow down-right |
| New alarm | Plus |
| Edit | Pencil |
| Delete | Trash |
| IN | Entry |
| TP | Target |
| Dark mode | Moon |
| Light mode | Sun |
| Triggered alarm | Ringing bell |
| Stop alarm | Bell off |
| Connectivity | Activity / Wi-Fi |
| Battery | Battery charging |
| Information | Info |
| Back | Left arrow |

Boom and Crash icons identify the instrument family.
They do not represent actual short-term price movement.

## 3. Theme Management

The application shall provide two complete themes:

- Dark Mode.
- Light Mode.

Dark Mode shall be the default theme.

Theme selection shall be controlled exclusively from
the Settings screen.

All screens and reusable components shall consume
centralized theme values.

Hardcoded component colors should be avoided.

Changing the theme shall:

- Update the entire interface.
- Preserve the current navigation destination.
- Preserve existing alarms.
- Preserve the monitoring service.
- Preserve active sound playback.
- Persist the selected preference.

System status and navigation bars shall visually
integrate with the selected theme.

## 4. Navigation Architecture

The application shall contain three primary destinations:

- Home.
- Alarms.
- Settings.

These destinations shall be accessible through a
persistent bottom navigation bar.

Secondary destinations:

- New Alarm.
- Edit Alarm.
- Triggered Alarm.
- Sound Selection.

### 4.1. Navigation Flow

Home
  -> Alarms (instrument filter applied or View All)
  -> Edit Alarm (tap an alarm card)
  -> Settings

Alarms
  -> New Alarm
  -> Edit Alarm

Settings
  -> Sound Selection
  -> Android Battery Settings

Any active screen
  -> Triggered Alarm presentation

The triggered alarm presentation shall take priority
when an audible price alarm is activated.

The bottom navigation bar shall be displayed only on Home,
Alarms and Settings. Secondary forms and sound selection
provide back navigation. Selecting the Alarms tab or View All
resets both filters.

AppNavHost uses EnterTransition.None and ExitTransition.None for
enter, exit, pop-enter and pop-exit. Navigation changes destinations
without the Compose navigation fade or slide transitions; Android
system animations and component-level gestures remain unaffected.

## 5. Home Screen

### 5.1. Purpose

Provide an immediate overview of instrument prices,
monitoring health and configured alarms.

### 5.2. Layout

The screen shall contain the following elements
in vertical order:

1. Application header.
2. Global connection status card.
3. Instruments section.
4. Instrument cards in a 2x2 grid.
5. My Alarms section.
6. Alarm cards.
7. Bottom navigation bar.

### 5.3. Header

Title:

Deriv Price Alarm

Subtitle:

Market monitoring

A settings icon shall appear on the right side
of the header.

### 5.4. Global Connection Status Card

Healthy state:

- Green status indicator.
- "Monitoreo activo".
- Healthy instrument count, such as 4/4.
- "Todos los instrumentos conectados".

Additional states shall include:

- Connecting.
- Partially connected.
- Reconnecting.
- Disconnected.

Connection information shall reflect actual
monitoring health rather than only WebSocket status.

### 5.5. Instrument Grid

The instrument grid shall maintain the following order:

| Left Column | Right Column |
|---|---|
| Boom 1000 | Boom 900 |
| Crash 900 | Crash 600 |

Each card shall display:

- Instrument family icon.
- Instrument name.
- Current price.
- Active alarm count.

Selecting a card shall open Alarms with that instrument selected.

Unavailable or stale prices shall not be presented
as current live prices.

### 5.6. My Alarms Section

The section shall display alarm cards and a View All action.
New alarms appear first; editing and activation changes preserve
their position.

Each card shall support:

- Alarm type identification.
- Target price presentation.
- Activation and deactivation.
- Editing by tapping the card.
- Immediate deletion by swiping either direction.

### 5.7. Alarm Creation Access

Home no longer contains a New Alarm button or a create shortcut.
New alarms are created from the Alarms screen, including when
opened from an instrument card on Home. This keeps the overview
focused on prices and existing alarms.

## 6. Alarm Card Component

The alarm card shall be reusable across Home,
and Alarms screens.

### 6.1. Card Structure

From left to right:

- Instrument name.
- IN or TP label.
- Target price and comparison operator.
- Activation switch.

The card itself is the edit target; the switch remains a separate
interactive control. No vertical ellipsis or action row is present.

### 6.2. Alarm Type Labels

IN:

- Blue text.
- Blue-tinted background.
- Label: IN.

TP:

- Green text.
- Green-tinted background.
- Label: TP.

### 6.3. Direction Indicators

Alarm cards shall use the greater-than-or-equal or
less-than-or-equal comparison operator without direction arrows.
Direction icons remain in the automatic direction form card.
Direction is determined by instrument and alarm type.

### 6.4. Alarm States

All switches use the shared `DerivSwitch` component.

| Property | Checked | Unchecked |
|---|---|---|
| Track | Primary blue | Transparent |
| Thumb | White | Secondary text color |
| Border | Transparent | Secondary text color |

Inactive and triggered alarms remain interactive and can be
reactivated. Status labels distinguish Activa, Desactivada and
Disparada; triggered status uses the rose accent. An unchecked
switch shall not resemble a disabled control.

### 6.5. Tap-to-Edit and Swipe-to-Delete

Tapping an alarm card opens its Edit Alarm screen directly. Tapping
the activation switch toggles the alarm without opening the form.

The shared AlarmCard uses Material 3 SwipeToDismissBox to support
deletion on Home and Alarms in both horizontal directions. During
a swipe, a rounded danger-colored background reveals a trash icon
on the exposed side. The positional threshold is 50% of the card's
width; Material 3 gesture/velocity behavior also applies.

A swipe that settles in either dismissed state immediately removes
the alarm without confirmation. An incomplete gesture returns the
card to its resting position. No undo action has been specified.
Form-based deletion still requires confirmation.

The three-dot menu and inline Edit/Delete actions are removed.
Alarm duplication remains outside scope.

If an alarm operation fails because alarm storage is known to be
write-blocked, the shared card is not permanently removed or
changed. After a failed swipe, its dismissal state is reset and
the navigation host shows the error dialog described in Section 7.7.

## 7. New Alarm and Edit Alarm Screens

### 7.1. Layout

The form shall contain:

1. Screen title.
2. Instrument selection.
3. Alarm type selection.
4. Target price input.
5. Automatic direction card.
6. Form action row (creation or editing mode).

### 7.2. Instrument Selection

Available instruments:

- Boom 1000.
- Boom 900.
- Crash 900.
- Crash 600.

Only one instrument may be selected.

When an initial instrument is supplied by navigation, it shall
be preselected. Instruments are presented as vertical radio options.

### 7.3. Alarm Type Selection

Two selectable cards shall appear side by side.

IN card:

- Entry icon.
- IN label.
- Entry subtitle.

TP card:

- Target icon.
- TP label.
- Take Profit subtitle.

The selected card shall use a highlighted background
and border.

### 7.4. Target Price Input

The input shall support decimal numeric values.

The entered value shall be validated before saving.

### 7.5. Automatic Direction Card

The direction card shall display:

- Direction icon.
- Ascendente or Descendente.
- Human-readable triggering condition.

The direction shall update immediately when the
instrument or alarm type changes.

The user shall not manually select the direction.

### 7.6. Form Actions

Creation mode:

- Title: Nueva alarma.
- One full-width primary button: Crear alarma.

Editing mode:

- Title: Editar alarma.
- Left action: outlined Eliminar button with trash icon and danger-colored border and text.
- Right action: filled primary Guardar button.

The two editing actions share a row, equal weight (1f), minimum
height of 52dp (AppDimensions.ButtonHeight), MaterialTheme.shapes.small
and MaterialTheme.typography.labelLarge. Both align vertically with
consistent spacing. The primary action remains disabled for invalid
prices.

Editing reuses the same form with existing values preloaded. Saving
activates the alarm and clears its triggered status while preserving
its ID and list position. The Eliminar action opens an explicit
confirmation dialog; cancelling it leaves the alarm unchanged.
Leaving the form without saving preserves the original alarm.

### 7.7. Validation Feedback

Invalid prices shall display clear validation feedback.

If the current price already satisfies the selected condition,
the form displays an amber warning and requests confirmation when
the user attempts to save. Continuing attempts to save the alarm; cancelling
preserves the unsaved form state. Triggering can occur on the next
received quotation after successful save.

Release hardening reuses the existing AlertDialog titled
Deriv Price Alarm. Once the service is bound, known write-blocked
storage also raises this dialog automatically. Failed create,
edit, delete or activation operations use storage-specific
feedback instead of claiming success. The exact current message is:

> Se detectó un problema en el almacenamiento de alarmas. Para proteger los datos originales, no se pueden guardar cambios. Las alarmas recuperadas pueden seguir sonando, pero sus cambios y los TP automáticos no quedarán guardados.

The normal alarm flow, color palette and form actions are unchanged.
No repair, export, or additional settings screen is introduced.

## 8. Alarm Management Screen

### 8.1. Purpose

Provide centralized management of all configured alarms.

### 8.2. Layout

1. Screen header.
2. Summary counters.
3. Instrument filter.
4. Status filters.
5. Filtered alarm count.
6. Alarm list.
7. Fixed bottom New Alarm button.
8. Bottom navigation bar.

### 8.3. Header

Title:

Mis alarmas

Subtitle:

Gestiona tus alertas de precio

The fixed bottom primary action is labeled Nueva alarma and
includes a plus icon. No separate header plus shortcut is present.
When the screen was opened from a Home instrument card, the
initial instrument is passed to the creation form.

### 8.4. Summary Counters

Three summary cards shall display:

- Totales.
- Activas.
- Disparadas.

Active counts shall use the success accent.

Triggered counts shall use the rose accent.

### 8.5. Instrument Filter

A dropdown shall provide:

- Todos.
- Boom 1000.
- Boom 900.
- Crash 900.
- Crash 600.

### 8.6. Status Filters

A status dropdown shall provide:

- Todos.
- Activas.
- Desactivadas.
- Disparadas.

Instrument and status filters shall work together.

A clear action shall reset both filters. New alarms appear first
without reordering existing alarms on edit or activation changes.
Automatically generated TP alarms appear first and use the same
TP badge, price, status, toggle, edit and swipe actions as any
other TP.

### 8.7. Empty State

When no alarms match the selected filters, display:

- Bell-off icon.
- "No hay alarmas en este filtro".

## 9. Instrument-Based Navigation

The dedicated Instrument Detail screen has been removed.
Selecting a Home instrument card opens the existing Alarms
screen with the corresponding instrument filter applied.
Selecting the Alarms tab or View All resets both filters.
Price charts, technical indicators and trading controls remain excluded.

## 10. Settings Screen

### 10.1. Header

Title:

Ajustes

Subtitle:

Configuración de la aplicación

### 10.2. Appearance Section

Section title:

APARIENCIA

Available setting:

- Modo oscuro.

A switch shall enable or disable Dark Mode.

The setting shall display a moon or sun icon
according to the selected theme.

### 10.3. Sound and Alarms Section

Section title:

SONIDOS

Available settings:

- Sonido de alarma IN.
- Sonido de alarma TP.

IN and TP sounds shall be independently configurable.

Sound selection offers the Android default alarm sound and a custom device alarm tone through the native picker. IN and TP use the same selection screen with independent saved preferences. The bundled audio remains an internal fallback. Playback uses the Android alarm volume; no dedicated volume or sound testing controls are displayed. Custom sound access after reboot and reopening the app was reported successful on Pixel 8a in 40.1.6.1; other device and system-policy combinations remain unverified.

### 10.4. Monitoring and Connectivity Section

Section title:

MONITOREO

Available settings:

- Estado de conexión.
- Alerta de desconexión.

The service status shall display the actual number
of healthy instruments.

The connection warning setting shall provide
an enable/disable switch.

Connection descriptions use the secondary text color; status
colors are reserved for the corresponding icon.
The warning switch persists its value and controls audible service warnings without affecting monitoring or reconnection.

### 10.5. Battery Section

Section title: BATERÍA

The battery optimization row displays the Android optimization
exemption status using secondary text and a status-colored icon.
An exemption does not guarantee unrestricted background operation.

### 10.6. Information Section

Section title:

INFORMACIÓN

Available information:

- Acerca de la aplicación.
- Application name.
- Installed application version, obtained from BuildConfig.VERSION_NAME (1.0.0 for this candidate).

## 11. Triggered Alarm Screen

### 11.1. Purpose

Allow immediate identification of triggered alarms
and provide a clear global stop action.

The interface shall be suitable for users waking up
during nighttime monitoring.

### 11.2. Layout

1. Large alarm indicator.
2. Triggered alarm title.
3. Supporting description.
4. Triggered alarm information cards.
5. Global stop sound button.
6. Current monitoring status.

### 11.3. Alarm Indicator

The session indicator, ringing bell icon and title use a common
semantic accent, selected from the first triggered alarm's type.

| Session type | Accent | Dark theme | Light theme |
|---|---|---|---|
| IN | Danger (rose/red) | #FB7185 | #E11D48 |
| TP | Success (green) | #34D399 | #15803D |

The circular background uses the session accent at 12% opacity.
Title: ¡Alarma activada!

The supporting text shows the number of triggered alarms and
the current audio state. Audio failure warnings remain amber;
monitoring status retains its own semantic colors. Card labels
continue to identify each individual alarm's type.

### 11.4. Triggered Alarm Information Card

Each card shall display:

- Instrument family icon.
- Instrument name.
- IN or TP label.
- Target price.
- Comparison operator.
- Detected price.
- Trigger timestamp.

The detected price shall receive strong visual emphasis.

The timestamp shall represent the actual trigger event,
not the current time when the screen is opened.

### 11.5. Multiple Triggered Alarms

Multiple triggered alarms shall appear as separate
information cards within the same alarm session.

Newly triggered alarms shall be added to the
existing presentation.

The first triggered alarm's sound and session accent shall continue.
No additional mixed IN/TP session styling or policy is required.

Sounds shall not overlap.

### 11.6. Global Stop Button

A prominent full-width button shall use the same session accent
as the header: danger/rose-red for IN and success/green for TP.
It shall display:

Detener alarma

The button shall:

- Stop current price alarm playback.
- Silence the active alarm session.
- Preserve persisted triggered alarm status.
- Preserve background monitoring.

The presentation closes directly after stopping, restoring the previous screen or lock screen. No separate confirmation screen is displayed.

### 11.7. Monitoring Status

A supporting status indicator shall display the
actual monitoring health.

Example:

Monitoreo activo · 4/4 instrumentos

### 11.8. Locked Screen Presentation

The intended experience shall resemble a native
Android alarm presentation.

When supported and permitted:

- Wake the device screen.
- Display triggered alarm information.
- Allow stopping the sound without unlocking.

This behavior depends on Android permissions
and full-screen presentation restrictions.

Notification-based controls shall remain available
as a fallback.

### 11.9. Phase 9 Runtime Presentation

MainActivity displays a non-dismissible dialog containing TriggeredAlarmScreen when the application is active. AlarmActivity provides the same screen for notification and eligible full-screen launches, including over the lock screen. AlarmScreenCoordinator coordinates both presentations. The alarm list scrolls while the global stop button remains accessible. The header displays the session count and audio state (preparing, playing or failed); a warning is displayed if audio fails. Monitoring health remains visible. Stopping closes the active presentation without unlocking the device or stopping monitoring.

Full-screen access is checked by the service; no additional in-app permission settings are provided. Notification controls remain the fallback. Emulator and Pixel 8a checks were reported successful, not a guarantee for every device.

## 12. Price Presentation

Prices shall follow a consistent numeric format.

Example:

12845.327

The format shall use:

- No thousands separators in the current Compose price display.
- Decimal point.
- Three decimal places for display.
- Consistent numeric alignment.

Internal price comparisons shall use the original
numeric values rather than rounded display values.

The existing watchdog handles stalled streams by reconnecting.
Additional UI invalidation, placeholder, or form-blocking behavior
for stale displayed quotations is deferred by agreement; it is
not part of this release hardening.

Alarm conditions shall use the corresponding
comparison operator.

Examples:

IN - Boom 1000: <= 12700.000

TP - Boom 1000: >= 12900.000

IN - Crash 900: >= 6600.000

TP - Crash 900: <= 6400.000

## 13. Reusable Compose Components

The following reusable components are proposed:

| Component | Responsibility |
|---|---|
| InstrumentCard | Instrument price summary |
| AlarmCard | Alarm presentation, tap-to-edit, toggle and bidirectional swipe deletion |
| AlarmTypeBadge | IN and TP identification |
| MarketIcon | Instrument family identification |
| ConnectionStatusCard | Global monitoring health |
| AlarmSummaryCard | Numeric summary |
| DerivSwitch | Alarm activation control |
| PrimaryButton | Main screen actions |
| SettingsItem | Settings row |
| SettingsSwitchItem | Toggle-based settings |
| SectionHeader | Consistent section headings |
| AppBottomBar | Primary navigation |
| TriggeredAlarmCard | Trigger event information |
| EmptyState | Empty lists and filtered results |
| ConfirmationDialog | Form deletion and immediate-trigger confirmation; not swipe deletion |

Components shall receive their data and event callbacks
through parameters.

Reusable visual components shall not directly manage
WebSocket connections, alarm persistence or audio playback.

## 14. Proposed UI Package Structure

ui/
  theme/
    Color.kt
    Theme.kt
    Type.kt
    Dimensions.kt

  components/
    InstrumentCard.kt
    AlarmCard.kt
    AlarmTypeBadge.kt
    MarketIcon.kt
    ConnectionStatusCard.kt
    AlarmSummaryCard.kt
    DerivSwitch.kt
    PrimaryButton.kt
    SettingsItem.kt
    SettingsSwitchItem.kt
    SettingsSection.kt
    FilterDropdown.kt
    MarketSelector.kt
    AlarmTypeSelector.kt
    AlarmDirectionCard.kt
    SectionHeader.kt
    TriggeredAlarmCard.kt
    EmptyState.kt
    ConfirmationDialog.kt

  screens/
    HomeScreen.kt
    AlarmsScreen.kt
    AlarmFormScreen.kt
    SettingsScreen.kt
    TriggeredAlarmScreen.kt
    SoundSettingsScreen.kt

  navigation/
    AppNavHost.kt
    AppScaffold.kt
    AppBottomBar.kt
    BottomNavItem.kt
    AppRoute.kt

  state/
    AppUiState.kt

  viewmodel/
    AppViewModel.kt

This structure reflects Phase 8 integration and Phase 9 components. Supporting component filenames remain illustrative.
The temporary demonstration activity and state were removed during
cleanup; post-cleanup installation was reported successful.
MainActivity hosts the Compose theme and AppScaffold. AppNavHost
receives live state and delegates operations to AppViewModel.

## 15. Responsive Layout and Accessibility

The interface shall:

- Support different Android screen sizes.
- Respect system window insets.
- Support vertical scrolling when required.
- Keep important actions accessible.
- Respect system font scaling.
- Provide accessible descriptions for icons.
- Maintain sufficient text contrast.
- Provide adequate interactive touch targets.
- Avoid relying exclusively on color.
- Support both Dark Mode and Light Mode.

Long alarm lists should use efficient lazy layouts.

Frequent price updates shall not reset scroll
positions, form inputs or navigation state.

## 16. Preview and Visual Validation

Reusable components and screens shall provide
Compose previews where practical.

Previews should include:

- Dark Mode.
- Light Mode.
- Active alarms.
- Inactive alarms.
- Triggered alarms.
- Healthy connection.
- Disconnected state.
- Empty alarm lists.
- Multiple triggered alarms.
- Separate IN and TP triggered screen previews in both themes.
- Alarm creation and editing actions in both themes.

Preview data shall be fictional and shall not
connect to the live monitoring service.

Phase 7 screens were validated with simulated state. Phase 8
connected the primary screens to live service data; the developer
reported successful functional validation. Phase 9 implemented final
triggered alarm presentation and Phase 10 refined the session accent
and alarm-management interactions. The developer reported successful
visual and interaction regression on the emulator and Pixel 8a.

Final visual validation shall be performed using
the Android emulator and a physical device.

## 17. Design Constraints

The following constraints shall be preserved:

- Approved Home screen visual identity.
- Four instruments arranged in a 2x2 grid.
- Consistent IN and TP identification.
- Automatic alarm direction.
- Independent IN and TP alarm records, including generated TP alerts.
- Fixed automatic TP generation on IN trigger; no trading execution.
- No Home creation button; direct edit and bidirectional swipe deletion.
- No application navigation fade or slide transitions.
- One global stop sound action.
- No overlapping alarm sounds.
- Theme switch located exclusively in Settings.
- No price charts.
- No alarm duplication.
- No automated trading controls.

The approved visual prototypes shall remain the
reference for screen composition and appearance.


## 18. Phase 8 Implementation Notes

Historical Phase 8 milestone: the launcher identity retained the
name Deriv Price Alarm and used a dark clock-and-chart icon with
blue, green and rose accents. The Phase 9 icon below supersedes it.
Adaptive and monochrome resources were introduced; themed icon
and older-device compatibility checks remain pending.

At the Phase 8 milestone the Settings label was provisional v0.2.0. The 40.1.2 release hardening step replaces it with the actual build version (Section 21).

## 19. Phase 9 Visual Identity and Implementation Notes

The launcher name remains Deriv Price Alarm. The final minimalist icon uses a flat dark background (#0B111C), blue clock outline (#60A5FA) and green market trend (#34D399). Adaptive foreground and background XML resources and a monochrome variant are retained. The foreground uses a 0.62 scale within the 108-unit viewport. Legacy launcher WebP resources were removed during cleanup; the developer reported successful installation.

TriggeredAlarmCard and TriggeredAlarmScreen are now live components. The provisional navigation destination and PlaceholderScreen were removed. Separate monitoring and alarm notifications coexist; the latter exposes the global stop action. At this milestone the version label remained provisional; it has since been aligned with build metadata in 40.1.2.

## 20. Phase 10 UX Refinement Notes

The approved UX changes have been implemented in the
feature/ux-refinement snapshot consolidated on 2026-12-16.

| Surface | Final behavior |
|---|---|
| Home | Existing alarm overview; no create button |
| AlarmCard | Tap to edit; outlined inactive switch remains interactive; swipe in either direction to delete |
| Edit Alarm | Equal-sized Eliminar and Guardar actions; save reactivates; form delete asks for confirmation |
| Alarm list | New alarms, including generated TP, appear first |
| Triggered Alarm | IN danger accent or TP success accent, based on first trigger |
| Navigation | No application NavHost enter/exit or pop transitions |

Automatic TP alarms require no new screen, setting or badge.
They appear as ordinary active TP alarms for the same instrument.
No special handling of mixed alarm sessions is introduced.

The developer reported successful full regression (27/27 emulator,
16/16 Pixel 8a) and subsequent focused UX regression (20/20 emulator,
12/12 Pixel 8a); both accompanied by 100/100 automated checks. These
are reported results, not independently rerun for this document review.

A configurable instrument grid with an add action and Deriv catalog
selection is a future design concept. The current release retains the
four fixed instruments and does not display an add-instrument control.

## 21. Phase 11 Release Hardening Notes

As of 2026-12-19, the approved Phase 10 visual identity and UX
remain unchanged. Only two user-visible release-hardening details
were introduced: the real installed version label (Section 10.6)
and existing-style storage error feedback when manual operations
cannot be persisted (Sections 6.5 and 7.7).

The developer confirmed the consolidated build and its functional
checks, then explicitly reported 15/15 focused Pixel 8a checks
including locked-screen alarm presentation, sound and notification
controls, background monitoring and custom sound after reopening
following a reboot. This is a focused device-specific result,
not independent test execution or validation across all devices.

No new screens, instrument picker, stale quotation treatment, or
full-screen permission controls are included. Systematic Do Not
Disturb and duration/battery checks remain in follow-up. Release
signing and final signed APK validation are pending.
