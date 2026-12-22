# NOVA UI — Custom Status Bar & Split Swipe Integration

## Architecture Overview

- **`statusbar/`**
  - `NovaStatusBarState.kt` — Immutable snapshot of real time, date, Wi-Fi, cellular signal/type, airplane mode, SIM state, and battery status.
  - `NovaSystemStatusRepository.kt` — Lifecycle-aware provider using `ConnectivityManager.NetworkCallback`, `BatteryManager`, `ACTION_TIME_TICK`/`TIME_CHANGED`/`TIMEZONE_CHANGED`, `Settings.Global.AIRPLANE_MODE_ON`, and guarded `TelephonyManager` lookups. Uses zero hardcoded or fake signal bars.
  - `NovaStatusBarViewModel.kt` — Exposes `statusState` and manages start/resume/stop cleanly.
  - `NovaCustomStatusBar.kt` — Translucent NOVANEX glass status bar with `WindowInsets.displayCutout` safety and adaptive Light/Dark/AMOLED styling.
- **`gestures/`**
  - `NovaGestureConfig.kt` — Computes effective swipe distance, velocity threshold, and animation duration from persistent preferences.
  - `NovaSplitStatusGesture.kt` — Scoped `pointerInput` detector strictly bound to the custom status bar (left 50% -> Notification Center, right 50% -> Control Center), plus vertical swipe-up close / swipe-down expand for open panels.
- **`controlcenter/`**
  - `NovaControlTile.kt` — Reusable animated glass quick tile card.
  - `NovaControlRepository.kt` — Real camera torch flashlight toggle (`CameraManager.setTorchMode` + `TorchCallback`), real media volume (`AudioManager`), real system state reads, and honest Android Settings panel shortcuts for restricted system toggles.
  - `NovaControlCenterViewModel.kt` — Manages live tile states, brightness, volume, and full-height expansion.
  - `NovaGlassControlCenter.kt` — Top-sliding glass Control Center supporting customizable tile visibility/order/size, brightness & volume sliders, swipe-up close, swipe-down expand, Back press, outside-tap dismiss, and switching to Notification Center.
- **`integration/`**
  - `NovaSystemBarController.kt` — Uses `WindowInsetsControllerCompat` to hide the system status bar while NOVA UI is focused and restore it when leaving the launcher or when disabled.
  - `NovaPanelNavigation.kt` — Coordinates mutually exclusive Notification Center / Control Center transitions scaled by animation speed.
- **Preferences**
  - Reuses existing `SettingsDataStore` (`nova_ui_settings`) and `LauncherRepository` backup export/import for `StatusBarConfig`.

## Platform Limitations (Third-Party Launcher)

- Does **not** intercept Android's protected system status bar gestures or modify other apps' windows.
- Does **not** use AccessibilityService, root, or undocumented APIs.
- Restricted toggles (Wi-Fi, Bluetooth, Mobile Data, Airplane Mode, Battery Saver, Location, Auto-Rotate without `WRITE_SETTINGS`, Display Brightness without `WRITE_SETTINGS`) honestly launch the native Android Settings panel.
- Mobile network type (`5G`/`4G`/`3G`) is shown only when Android permits reading it without requesting unnecessary sensitive permissions.

## Verification Checklist (Android 8–16)

1. Verify the Android status bar hides while NOVA UI is focused and restores when switching apps, opening Settings, or disabling **Enable Custom Status Bar** in **Customization → Status Bar**.
2. Swipe down on the **left** half of the custom status bar to open **Notification Center**; swipe up or press Back to close.
3. Swipe down on the **right** half of the custom status bar to open **Glass Control Center**; swipe down again on the header handle to expand full height, swipe up or tap outside to close.
4. Confirm horizontal home paging, double tap, long press, App Drawer swipe-up, and edge Back gestures remain unobstructed.
5. Toggle tile visibility/order, tile size, height, sensitivity, swipe distance, and appearance mode (Light Glass / Dark AMOLED Glass / Adaptive) and confirm persistence after process restart.
6. Verify Flashlight toggles cleanly on devices with flash (and degrades gracefully without flash), and Settings panels open cleanly without crashes.
