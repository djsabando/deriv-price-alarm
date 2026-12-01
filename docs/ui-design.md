
# Deriv Price Alarm — UI/UX Design Specification

| Property | Value |
|---|---|
| Project | Deriv Price Alarm |
| Target version | v0.2.0 |
| UI framework | Jetpack Compose |
| Design system | Material 3 |
| Default theme | Dark Mode |
| Status | Phase 9 visual implementation validated; Git closure pending |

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
| Error | #DC2626 | Stop alarm and destructive actions |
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
| Triggered Background | #351B29 | Triggered alarm indicator |
| Triggered Icon Background | #502337 | Triggered alarm icon |

### 2.2. Light Mode Color Palette

| Token | Hexadecimal | Usage |
|---|---|---|
| Background | #F1F5F9 | Main screen background |
| Surface | #FFFFFF | Cards and containers |
| Primary | #2563EB | Primary actions |
| Primary Accent | #2563EB | Selected navigation and IN labels |
| Success | #15803D | Healthy status and ascending direction |
| Danger | #E11D48 | Descending direction and alerts |
| Error | #DC2626 | Stop alarm and destructive actions |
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
| Triggered Background | #FFE4E6 | Triggered alarm indicator |
| Triggered Icon Background | #FECDD3 | Triggered alarm icon |

### 2.3. Semantic Colors

Colors shall communicate consistent meanings throughout
the application.

- Blue: primary actions and IN alarm identification.
- Green: healthy monitoring, TP identification,
  active alarm counts and ascending price conditions.
- Rose: descending price conditions and triggered status.
- Red: stop alarm actions and destructive operations.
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
| Context menu | Vertical ellipsis |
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
  -> Alarms (instrument filter applied)
  -> New Alarm
  -> Edit Alarm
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
7. New Alarm button.
8. Bottom navigation bar.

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
- Editing.
- Deletion.

### 5.7. New Alarm Button

A full-width blue primary button shall display:

+ Nueva alarma

Selecting it shall open the alarm creation form.

## 6. Alarm Card Component

The alarm card shall be reusable across Home,
and Alarms screens.

### 6.1. Card Structure

From left to right:

- Instrument name.
- IN or TP label.
- Target price and comparison operator.
- Activation switch.
- Context menu.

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

### 6.5. Context Menu

The vertical ellipsis shall expand an inline action row with a
divider and exactly two actions (no popup menu):

- Editar.
- Eliminar.

Edit shall use a pencil icon and blue accent.

Delete shall use a trash icon and a destructive accent.

Deletion shall require confirmation.

Alarm duplication shall not be included.

## 7. New Alarm and Edit Alarm Screens

### 7.1. Layout

The form shall contain:

1. Screen title.
2. Instrument selection.
3. Alarm type selection.
4. Target price input.
5. Automatic direction card.
6. Primary confirmation button.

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

### 7.6. Primary Action

Creation mode:

- Title: Nueva alarma.
- Button: Crear alarma.

Editing mode:

- Title: Editar alarma.
- Button: Guardar cambios.

Editing shall reuse the same form and preload
the existing alarm values.

### 7.7. Validation Feedback

Invalid prices shall display clear validation feedback.

If the current price already satisfies the selected
condition, the interface should warn the user that
the alarm may trigger immediately.

## 8. Alarm Management Screen

### 8.1. Purpose

Provide centralized management of all configured alarms.

### 8.2. Layout

1. Screen header.
2. New alarm shortcut.
3. Summary counters.
4. Instrument filter.
5. Status filters.
6. Filtered alarm count.
7. Alarm list.
8. New Alarm button.
9. Bottom navigation bar.

### 8.3. Header

Title:

Alarmas

Subtitle:

Administra tus alertas de precio

A blue plus button shall appear on the right.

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

Sound selection offers the Android default alarm sound and a custom device alarm tone through the native picker. IN and TP use the same selection screen with independent saved preferences. The bundled audio remains an internal fallback. Playback uses the Android alarm volume; no dedicated volume or sound testing controls are displayed. Custom URI access after reboot remains a validation item.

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
- Installed application version.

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

The active alarm indicator shall contain:

- Large circular background.
- Ringing bell icon.
- Rose accent.

Title:

¡Alarma disparada!

Subtitle:

Precio objetivo alcanzado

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

The first triggered alarm's sound shall continue.

Sounds shall not overlap.

### 11.6. Global Stop Button

A prominent full-width red button shall display:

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
| AlarmCard | Alarm presentation and actions |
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
| ConfirmationDialog | Destructive action confirmation |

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

Preview data shall be fictional and shall not
connect to the live monitoring service.

Phase 7 screens were validated with simulated state. Phase 8
connected the primary screens to live service data; the developer
reported successful functional validation. Final triggered alarm
presentation remains pending.

Final visual validation shall be performed using
the Android emulator and a physical device.

## 17. Design Constraints

The following constraints shall be preserved:

- Approved Home screen visual identity.
- Four instruments arranged in a 2x2 grid.
- Consistent IN and TP identification.
- Automatic alarm direction.
- Independent IN and TP alarms.
- One global stop sound action.
- No overlapping alarm sounds.
- Theme switch located exclusively in Settings.
- No price charts.
- No alarm duplication.
- No automated trading controls.

The approved visual prototypes shall remain the
reference for screen composition and appearance.


## 18. Phase 8 Implementation Notes

The launcher identity retains the name Deriv Price Alarm and uses
a dark clock-and-chart icon with blue, green and rose accents.
Adaptive and monochrome resources were introduced; themed icon
and older-device compatibility checks remain pending.

The Settings version label is currently a provisional v0.2.0
label, not a verified installed-version value. It must be aligned
with build metadata before release.

## 19. Phase 9 Visual Identity and Implementation Notes

The launcher name remains Deriv Price Alarm. The final minimalist icon uses a flat dark background (#0B111C), blue clock outline (#60A5FA) and green market trend (#34D399). Adaptive foreground and background XML resources and a monochrome variant are retained. The foreground uses a 0.62 scale within the 108-unit viewport. Legacy launcher WebP resources were removed during cleanup; the developer reported successful installation.

TriggeredAlarmCard and TriggeredAlarmScreen are now live components. The provisional navigation destination and PlaceholderScreen were removed. Separate monitoring and alarm notifications coexist; the latter exposes the global stop action. The provisional Settings version label remains a release preparation item.
