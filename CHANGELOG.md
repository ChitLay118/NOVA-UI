# Changelog

All notable changes to **NOVA UI** by NOVANEX will be documented in this file.

## [1.0.0] - 2026-12-21

### Added
- Native Android HOME launcher (`com.novanex.novaui`) built with Kotlin, Jetpack Compose, and Material 3.
- Original **NOVANEX Glass UI** design language with Light Glass, Dark AMOLED Glass, and Automatic Adaptive modes.
- Full glass physics customization (transparency, blur intensity, opacity, corner radius, accent color, background dim, border/shadow intensity, clock fonts).
- Multi-page home screen with configurable grids (`4×5`, `4×6`, `5×5`, `5×6`), floating glass dock, folders, edit mode reordering, and overview.
- Real `PackageManager` app drawer with search, alphabetical/recent/frequent/category sorting, hidden apps, custom labels, App Info, and uninstall actions.
- Smart Glass Control Center with native Android settings panels, live battery status, and media volume control.
- Real Android `AppWidgetHost` / `AppWidgetManager` support alongside built-in Smart Widgets (Clock, Weather, Battery, Calendar).
- Optional no-key Open-Meteo weather with graceful offline manual fallback.
- Wallpaper Studio featuring procedural NOVANEX canvas wallpapers, zero-permission Photo Picker, and `WallpaperManager` integration.
- Configurable gesture system (Swipe Up/Down, Double Tap, Pinch In, Long Press).
- Local-first Room + DataStore persistence with JSON backup export, import, previous snapshot restore, and reset.
- Automated GitHub Actions release pipeline generating signed ARMv7 APK, ARM64 APK, Universal APK, AAB, checksums (SHA-1/256/512), `build-info.json`, and `signing-info.txt`.
