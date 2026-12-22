package com.novanex.novaui.domain.models

import androidx.compose.ui.graphics.Color

enum class AppearanceMode(val label: String) {
    LIGHT_GLASS("Light Glass"),
    DARK_AMOLED_GLASS("Dark AMOLED Glass"),
    ADAPTIVE("Automatic Adaptive")
}

enum class GridPreset(val cols: Int, val rows: Int, val label: String) {
    G4X5(4, 5, "4 × 5"),
    G4X6(4, 6, "4 × 6"),
    G5X5(5, 5, "5 × 5"),
    G5X6(5, 6, "5 × 6")
}

enum class DrawerSortMode(val label: String) {
    ALPHABETICAL("Alphabetical"),
    RECENT("Recently Installed"),
    FREQUENT("Frequently Used"),
    CATEGORY("Categories")
}

enum class AppCategory(val label: String) {
    ALL("All"),
    COMMUNICATION("Communication"),
    SOCIAL("Social"),
    MEDIA("Media"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    SYSTEM("System"),
    OTHER("Other")
}

enum class GestureAction(val label: String) {
    NONE("None"),
    OPEN_DRAWER("Open App Drawer"),
    OPEN_SEARCH("Open App Search"),
    OPEN_NOTIFICATION_CENTER("NOVA Notification Center"),
    EXPAND_NOTIFICATIONS("System Notification Shade"),
    OPEN_CONTROL_PANEL("Control Center"),
    OPEN_CUSTOMIZATION("Customization Center"),
    OPEN_OVERVIEW("Page Overview"),
    OPEN_WALLPAPERS("Wallpaper Studio")
}

enum class AnimationPreset(val label: String) {
    FLUID_SPRING("Fluid Spring"),
    GLASS_MORPH("Glass Morph"),
    CRISP_MINIMAL("Crisp Minimal"),
    SILKY_SCALE("Silky Scale")
}

enum class ClockFontStyle(val label: String) {
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Plus Jakarta Sans"),
    INTER("Inter"),
    JETBRAINS_MONO("JetBrains Mono")
}

enum class SmartWidgetType(val label: String, val defaultColSpan: Int, val defaultRowSpan: Int) {
    CLOCK("Digital Clock", 4, 2),
    WEATHER("Weather & Atmosphere", 2, 1),
    BATTERY("Power & Storage", 2, 1),
    CALENDAR("Upcoming Day", 4, 1)
}

data class GlassConfig(
    val appearanceMode: AppearanceMode = AppearanceMode.DARK_AMOLED_GLASS,
    val glassTransparency: Float = 0.82f, // 0.35..0.95
    val blurIntensity: Float = 0.50f,     // 0.0..1.0
    val surfaceOpacity: Float = 0.72f,    // 0.35..0.95
    val cornerRadiusDp: Float = 24f,      // 12..34
    val accentColorHex: Long = 0xFF8B9FC4,
    val backgroundDim: Float = 0.24f,     // 0.0..0.75
    val borderIntensity: Float = 0.45f,   // 0.0..1.0
    val shadowIntensity: Float = 0.30f,   // 0.0..1.0
    val clockFontStyle: ClockFontStyle = ClockFontStyle.SPACE_GROTESK,
    val wallpaperId: String = "nova_obsidian_aurora",
    val customWallpaperUri: String? = null
)

data class HomeSettings(
    val gridPreset: GridPreset = GridPreset.G4X5,
    val iconSizeDp: Float = 56f,          // 44..68
    val showLabels: Boolean = true,
    val dockCount: Int = 4,               // 3..5
    val pageCount: Int = 2,               // 1..6
    val weatherCity: String = "San Francisco",
    val weatherManualTempC: Int = 21,
    val weatherManualCondition: String = "Clear Sky",
    val weatherUseOnline: Boolean = false,
    val animationPreset: AnimationPreset = AnimationPreset.FLUID_SPRING,
    val animationSpeed: Float = 1.0f,     // 0.5..1.8
    val gestureSwipeUp: GestureAction = GestureAction.OPEN_DRAWER,
    val gestureSwipeDown: GestureAction = GestureAction.EXPAND_NOTIFICATIONS,
    val gestureDoubleTap: GestureAction = GestureAction.OPEN_CONTROL_PANEL,
    val gesturePinch: GestureAction = GestureAction.OPEN_OVERVIEW,
    val gestureLongPress: GestureAction = GestureAction.OPEN_OVERVIEW,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val drawerShowCategories: Boolean = true,
    val drawerShowSearchBar: Boolean = true
)

enum class ControlTileSize(val label: String, val heightDp: Float) {
    COMPACT("Compact", 62f),
    MEDIUM("Medium", 74f),
    LARGE("Large", 86f)
}

enum class ControlTileType(val id: String, val label: String) {
    WIFI("wifi", "Wi-Fi"),
    BLUETOOTH("bluetooth", "Bluetooth"),
    AIRPLANE("airplane", "Airplane Mode"),
    MOBILE_DATA("mobile_data", "Mobile Data"),
    FLASHLIGHT("flashlight", "Flashlight"),
    AUTO_ROTATE("auto_rotate", "Auto Rotate"),
    DARK_MODE("dark_mode", "Dark Mode"),
    BATTERY_SAVER("battery_saver", "Battery Saver"),
    LOCATION("location", "Location"),
    DISPLAY_SETTINGS("display_settings", "Display");

    companion object {
        val defaultOrder: List<String> = entries.map { it.id }
        val defaultIds: Set<String> = defaultOrder.toSet()

        fun fromId(id: String): ControlTileType? = entries.firstOrNull { it.id == id }
    }
}

data class StatusBarConfig(
    val enabled: Boolean = true,
    val showTime: Boolean = true,
    val showDate: Boolean = false,
    val showWifi: Boolean = true,
    val showMobileSignal: Boolean = true,
    val showNetworkType: Boolean = true,
    val showBatteryPercent: Boolean = true,
    val showChargingIndicator: Boolean = true,
    val heightDp: Float = 38f, // 28..52
    val enableLeftSwipeNotification: Boolean = true,
    val enableRightSwipeControlCenter: Boolean = true,
    val gestureSensitivity: Float = 1.0f, // 0.5..1.8
    val swipeDistanceDp: Float = 44f, // 24..96
    val gestureAnimationSpeed: Float = 1.0f, // 0.5..1.8
    val controlCenterGlassBackground: Boolean = true,
    val controlCenterTileSize: ControlTileSize = ControlTileSize.MEDIUM,
    val showBrightnessSlider: Boolean = true,
    val showVolumeShortcut: Boolean = true,
    val visibleControlTiles: Set<String> = ControlTileType.defaultIds,
    val tileOrder: List<String> = ControlTileType.defaultOrder
)

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val installTimeMs: Long,
    val isSystemApp: Boolean,
    val isHidden: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchMs: Long = 0L,
    val customLabel: String? = null
) {
    val displayLabel: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
}

data class HomeShortcut(
    val id: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val pageIndex: Int,
    val position: Int
)

data class HomeFolder(
    val id: String,
    val name: String,
    val pageIndex: Int,
    val position: Int,
    val items: List<FolderAppRef> = emptyList()
)

data class FolderAppRef(
    val packageName: String,
    val activityName: String,
    val label: String
)

data class DockEntry(
    val position: Int,
    val packageName: String,
    val activityName: String,
    val label: String
)

data class PlacedWidget(
    val id: String,
    val pageIndex: Int,
    val orderIndex: Int,
    val isAndroidAppWidget: Boolean,
    val smartType: SmartWidgetType? = null,
    val appWidgetId: Int = -1,
    val providerPackage: String? = null,
    val providerClass: String? = null,
    val label: String = "",
    val colSpan: Int = 4,
    val rowSpan: Int = 1
)

data class WeatherSnapshot(
    val city: String,
    val tempC: Int,
    val condition: String,
    val isLive: Boolean,
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class BatterySnapshot(
    val percent: Int = 85,
    val isCharging: Boolean = false,
    val statusText: String = "Discharging",
    val temperatureC: Float = 28.0f
)

data class BuiltInWallpaper(
    val id: String,
    val title: String,
    val subtitle: String,
    val colors: List<Color>,
    val accentHex: Long,
    val isDark: Boolean
)

sealed interface LauncherOverlay {
    data object None : LauncherOverlay
    data class AppDrawer(val focusSearch: Boolean = false) : LauncherOverlay
    data object ControlPanel : LauncherOverlay
    data object NotificationCenter : LauncherOverlay
    data object Customization : LauncherOverlay
    data object WidgetPicker : LauncherOverlay
    data object WallpaperPicker : LauncherOverlay
    data object Overview : LauncherOverlay
    data class FolderDialog(val folderId: String) : LauncherOverlay
    data object About : LauncherOverlay
}

object NovaWallpapers {
    val all: List<BuiltInWallpaper> = listOf(
        BuiltInWallpaper(
            id = "nova_obsidian_aurora",
            title = "Obsidian Aurora",
            subtitle = "Deep glass indigo & cyan prism",
            colors = listOf(Color(0xFF070A12), Color(0xFF10203A), Color(0xFF1C355E), Color(0xFF332059)),
            accentHex = 0xFF8B9FC4,
            isDark = true
        ),
        BuiltInWallpaper(
            id = "nova_cyber_prism",
            title = "Prism Flux",
            subtitle = "Electric sapphire & violet glow",
            colors = listOf(Color(0xFF080D1F), Color(0xFF0E3E7A), Color(0xFF4B208A), Color(0xFF1A1033)),
            accentHex = 0xFF66B2FF,
            isDark = true
        ),
        BuiltInWallpaper(
            id = "nova_frost_horizon",
            title = "Frost Horizon",
            subtitle = "Airy silver mist & glacial blue",
            colors = listOf(Color(0xFFEAF0F8), Color(0xFFCFE0F2), Color(0xFFDDE7F5), Color(0xFFB7CBE3)),
            accentHex = 0xFF4E6F9E,
            isDark = false
        ),
        BuiltInWallpaper(
            id = "nova_pearl_mist",
            title = "Pearl Mist",
            subtitle = "Warm alabaster & soft slate",
            colors = listOf(Color(0xFFF4F6F9), Color(0xFFE2E6EE), Color(0xFFCBD4E4), Color(0xFFF0EBF4)),
            accentHex = 0xFF6E7FA3,
            isDark = false
        ),
        BuiltInWallpaper(
            id = "nova_midnight_emerald",
            title = "Deep Emerald",
            subtitle = "AMOLED slate with jade luminescence",
            colors = listOf(Color(0xFF050B0B), Color(0xFF0B2A2C), Color(0xFF154242), Color(0xFF0B1624)),
            accentHex = 0xFF6BC4B3,
            isDark = true
        ),
        BuiltInWallpaper(
            id = "nova_velvet_dusk",
            title = "Velvet Dusk",
            subtitle = "Twilight rose & cosmic charcoal",
            colors = listOf(Color(0xFF0D0A14), Color(0xFF2B1C3D), Color(0xFF5A3256), Color(0xFF1A1D24)),
            accentHex = 0xFFC494B8,
            isDark = true
        )
    )

    fun byId(id: String): BuiltInWallpaper =
        all.firstOrNull { it.id == id } ?: all.first()
}

object NovaAccentPresets {
    val colors: List<Pair<String, Long>> = listOf(
        "NOVANEX Mist" to 0xFF8B9FC4,
        "Glacier Cyan" to 0xFF5CC8FF,
        "Prism Violet" to 0xFFA28BFF,
        "Jade Pulse" to 0xFF6BC4B3,
        "Rose Quartz" to 0xFFD08FB5,
        "Warm Amber" to 0xFFD9A96E,
        "Silver Frost" to 0xFFB8C2D1
    )
}
