# NOVA UI

**Powered by NOVANEX** — *Beyond the Ordinary.*

NOVA UI is a native Kotlin & Jetpack Compose Android HOME launcher featuring the original **NOVANEX Glass UI** design language, real Android `AppWidgetHost` support, local-first Room + DataStore persistence, gestures, smart control center, and an automated GitHub Actions release pipeline producing signed ABI-split APKs and an Android App Bundle.

---

## Features

- **Real Android HOME Launcher**: Declares `MAIN` / `HOME` / `DEFAULT` intent filters and `<queries>` package visibility for Android 8.0+ (API 26–36).
- **NOVANEX Glass UI**: Original translucent glassmorphism with Light Glass, Dark AMOLED Glass, and Automatic Adaptive theme modes.
- **Deep Glass Physics Customization**: Glass transparency, blur intensity (`Modifier.blur` on Android 12+ with graceful fallbacks), surface opacity, corner radius, accent color, background dim, border intensity, shadow intensity, and clock font selector (`Space Grotesk`, `Plus Jakarta Sans`, `Inter`, `JetBrains Mono`).
- **Customizable Home Screen**: Multi-page pager (`1–6` pages), grid presets (`4×5`, `4×6`, `5×5`, `5×6`), adjustable icon size, labels, floating glass dock (`3–5` icons), folders (create/rename/delete/add/remove), and edit mode reordering.
- **Smart Glass App Drawer**: Swipe-up gesture, live search, Alphabetical / Recently Installed / Frequently Used / Category sorting, hidden apps manager, custom labels, App Info, and uninstall shortcuts via real `PackageManager`.
- **Smart Glass Control Center**: Native Android panels/intents for Wi-Fi, Bluetooth, Airplane mode, Display Brightness, Volume slider (`AudioManager`), Battery status, Theme cycling, and System Settings.
- **Real Android Widget System**: Supports both NOVANEX Smart Widgets (Clock, Weather, Battery, Calendar) and genuine third-party Android App Widgets via `AppWidgetManager` & `AppWidgetHost`.
- **Wallpaper Studio**: Six procedural NOVANEX canvas wallpapers plus zero-permission Android Photo Picker (`PickVisualMedia`) and optional `WallpaperManager` apply.
- **Gesture Engine**: Configurable Swipe Up, Swipe Down, Double Tap, Pinch In, and Long Press actions.
- **Local-First Backup & Restore**: Export/import configuration JSON, restore previous snapshot, and reset launcher defaults—no Firebase, accounts, or cloud required.

---

## Technical Architecture

- **Language & UI**: Kotlin, Jetpack Compose, Material 3
- **Architecture**: MVVM + Clean Architecture
- **Persistence**: Room (`nova_ui_launcher.db`) + Preferences DataStore (`nova_ui_settings`)
- **System APIs**: `PackageManager`, `AppWidgetManager`, `AppWidgetHost`, `WallpaperManager`, `BatteryManager`, `AudioManager`
- **Minimum SDK**: 26 (Android 8.0) · **Target/Compile SDK**: 36 · **Java**: 17

---

## Version Management

Official release versions are injected dynamically through Gradle project properties:

```bash
./gradlew assembleRelease -POFFICIAL_RELEASE=true -PVERSION_NAME=1.0.0 -PVERSION_CODE=1
./gradlew bundleRelease  -POFFICIAL_RELEASE=true -PVERSION_NAME=1.0.0 -PVERSION_CODE=1
```

For local development without properties, safe fallback values (`1.0.0-dev` / `1`) are used. Official release builds fail fast if `VERSION_NAME`, `VERSION_CODE`, or signing secrets are missing or invalid.

---

## Understanding ABI Outputs

Every official GitHub Release uploads four installable/distribution artifacts:

| File | Description |
|------|-------------|
| `NOVA-UI-<version>-armv7.apk` | 32-bit ARM (`armeabi-v7a`) APK for older phones. |
| `NOVA-UI-<version>-arm64.apk` | 64-bit ARM (`arm64-v8a`) APK — recommended for modern devices. |
| `NOVA-UI-<version>-universal.apk` | Universal APK compatible with both `armeabi-v7a` and `arm64-v8a`. |
| `NOVA-UI-<version>.aab` | Single signed Android App Bundle for Google Play distribution. |

> **Note:** NOVA UI currently ships pure Kotlin/Compose without custom native `.so` libraries. Consequently, the `armv7`, `arm64`, and `universal` APKs contain identical architecture-independent bytecode while fulfilling the requested distribution variants cleanly.

---

## Signing Setup (GitHub Actions Secrets)

### 1. Generate a Release Keystore (once — reuse forever)

```bash
keytool -genkeypair -v \
  -keystore novaui-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias novaui
```

### 2. Convert Keystore to Base64

- **Linux / macOS / Termux:**
  ```bash
  base64 -w 0 novaui-release.jks > keystore.b64
  ```
- **macOS (BSD base64):**
  ```bash
  base64 -i novaui-release.jks | tr -d '\n' > keystore.b64
  ```

### 3. Add GitHub Repository Secrets

Navigate to **Settings → Secrets and variables → Actions → New repository secret**:

- `KEYSTORE_BASE64` — contents of `keystore.b64`
- `KEYSTORE_PASSWORD` — keystore password
- `KEY_ALIAS` — alias used when creating the keystore (e.g., `novaui`)
- `KEY_PASSWORD` — key password

Never commit `.jks`, `.keystore`, or password files to Git.

---

## Triggering a Release

### Option A: Push a Version Tag
```bash
git tag v1.0.0
git push origin v1.0.0
```

### Option B: Manual Workflow Dispatch
Go to **Actions → NOVA UI Android Release → Run workflow**, enter `version_name` (e.g., `1.0.0`), `version_code` (e.g., `1`), and optional release notes.

---

## Artifact Checksums vs. Signing Certificate Fingerprints

1. **Artifact Checksums (`NOVA-UI-<version>-checksums.txt`)**: SHA-1, SHA-256, and SHA-512 hashes calculated over the final signed APK/AAB bytes to verify download integrity.
2. **Signing Certificate Fingerprints (`NOVA-UI-<version>-signing-info.txt`)**: SHA-1 and SHA-256 fingerprints of the developer certificate extracted via `apksigner` / `jarsigner`, proving every update comes from the same NOVANEX keystore.

### Verify Checksums (Linux / Termux)

```bash
sha1sum   NOVA-UI-1.0.0-universal.apk
sha256sum NOVA-UI-1.0.0-universal.apk
sha512sum NOVA-UI-1.0.0-universal.apk
```

Compare each output against `NOVA-UI-1.0.0-checksums.txt`.

---

## Local Testing

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

---

## Troubleshooting

- **Missing signing secret error**: Confirm all 4 GitHub Secrets are configured. Official releases intentionally refuse debug signing.
- **NOVA UI not appearing as default launcher**: Open Android *Settings → Apps → Default apps → Home app* and select **NOVA UI**.
- **Third-party widget needs permission**: Some devices prompt for *Bind AppWidget* confirmation the first time a widget is placed.
- **Offline weather**: Weather uses manual city/temperature defaults unless you enable optional no-key Open-Meteo lookup in *Customization → Home*.

---

© 2026 NOVANEX. Licensed under the MIT License.
