package com.novanex.novaui.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.novanex.novaui.domain.models.AnimationPreset
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ClockFontStyle
import com.novanex.novaui.domain.models.ControlTileSize
import com.novanex.novaui.domain.models.ControlTileType
import com.novanex.novaui.domain.models.DrawerSortMode
import com.novanex.novaui.domain.models.GestureAction
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.GridPreset
import com.novanex.novaui.domain.models.HomeSettings
import com.novanex.novaui.domain.models.StatusBarConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_ui_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode")
        val GLASS_TRANSPARENCY = floatPreferencesKey("glass_transparency")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val SURFACE_OPACITY = floatPreferencesKey("surface_opacity")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val ACCENT_COLOR_HEX = longPreferencesKey("accent_color_hex")
        val BACKGROUND_DIM = floatPreferencesKey("background_dim")
        val BORDER_INTENSITY = floatPreferencesKey("border_intensity")
        val SHADOW_INTENSITY = floatPreferencesKey("shadow_intensity")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")

        val GRID_PRESET = stringPreferencesKey("grid_preset")
        val ICON_SIZE = floatPreferencesKey("icon_size")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val DOCK_COUNT = intPreferencesKey("dock_count")
        val PAGE_COUNT = intPreferencesKey("page_count")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_MANUAL_TEMP = intPreferencesKey("weather_manual_temp")
        val WEATHER_MANUAL_COND = stringPreferencesKey("weather_manual_cond")
        val WEATHER_USE_ONLINE = booleanPreferencesKey("weather_use_online")
        val ANIMATION_PRESET = stringPreferencesKey("animation_preset")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val GESTURE_SWIPE_UP = stringPreferencesKey("gesture_swipe_up")
        val GESTURE_SWIPE_DOWN = stringPreferencesKey("gesture_swipe_down")
        val GESTURE_DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val GESTURE_PINCH = stringPreferencesKey("gesture_pinch")
        val GESTURE_LONG_PRESS = stringPreferencesKey("gesture_long_press")
        val DRAWER_SORT = stringPreferencesKey("drawer_sort")
        val DRAWER_SHOW_CATEGORIES = booleanPreferencesKey("drawer_show_categories")
        val DRAWER_SHOW_SEARCH = booleanPreferencesKey("drawer_show_search")

        // Custom Status Bar & Split Control Center
        val SB_ENABLED = booleanPreferencesKey("sb_enabled")
        val SB_SHOW_TIME = booleanPreferencesKey("sb_show_time")
        val SB_SHOW_DATE = booleanPreferencesKey("sb_show_date")
        val SB_SHOW_WIFI = booleanPreferencesKey("sb_show_wifi")
        val SB_SHOW_MOBILE_SIGNAL = booleanPreferencesKey("sb_show_mobile_signal")
        val SB_SHOW_NETWORK_TYPE = booleanPreferencesKey("sb_show_network_type")
        val SB_SHOW_BATTERY_PERCENT = booleanPreferencesKey("sb_show_battery_percent")
        val SB_SHOW_CHARGING_INDICATOR = booleanPreferencesKey("sb_show_charging_indicator")
        val SB_HEIGHT_DP = floatPreferencesKey("sb_height_dp")
        val SB_LEFT_SWIPE_NOTIF = booleanPreferencesKey("sb_left_swipe_notif")
        val SB_RIGHT_SWIPE_CC = booleanPreferencesKey("sb_right_swipe_cc")
        val SB_GESTURE_SENSITIVITY = floatPreferencesKey("sb_gesture_sensitivity")
        val SB_SWIPE_DISTANCE_DP = floatPreferencesKey("sb_swipe_distance_dp")
        val SB_ANIMATION_SPEED = floatPreferencesKey("sb_animation_speed")
        val CC_GLASS_BACKGROUND = booleanPreferencesKey("cc_glass_background")
        val CC_TILE_SIZE = stringPreferencesKey("cc_tile_size")
        val CC_SHOW_BRIGHTNESS = booleanPreferencesKey("cc_show_brightness")
        val CC_SHOW_VOLUME = booleanPreferencesKey("cc_show_volume")
        val CC_VISIBLE_TILES = stringPreferencesKey("cc_visible_tiles")
        val CC_TILE_ORDER = stringPreferencesKey("cc_tile_order")

        val INITIALIZED = booleanPreferencesKey("initialized_defaults")
        val PREVIOUS_BACKUP_JSON = stringPreferencesKey("previous_backup_json")
    }

    val glassConfig: Flow<GlassConfig> = context.novaDataStore.data.map { p ->
        GlassConfig(
            appearanceMode = enumOrDefault(p[Keys.APPEARANCE_MODE], AppearanceMode.DARK_AMOLED_GLASS),
            glassTransparency = p[Keys.GLASS_TRANSPARENCY] ?: 0.72f,
            blurIntensity = p[Keys.BLUR_INTENSITY] ?: 0.65f,
            surfaceOpacity = p[Keys.SURFACE_OPACITY] ?: 0.62f,
            cornerRadiusDp = p[Keys.CORNER_RADIUS] ?: 26f,
            accentColorHex = p[Keys.ACCENT_COLOR_HEX] ?: 0xFF8B9FC4,
            backgroundDim = p[Keys.BACKGROUND_DIM] ?: 0.22f,
            borderIntensity = p[Keys.BORDER_INTENSITY] ?: 0.55f,
            shadowIntensity = p[Keys.SHADOW_INTENSITY] ?: 0.45f,
            clockFontStyle = enumOrDefault(p[Keys.CLOCK_FONT], ClockFontStyle.SPACE_GROTESK),
            wallpaperId = p[Keys.WALLPAPER_ID] ?: "nova_obsidian_aurora",
            customWallpaperUri = p[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() }
        )
    }

    val homeSettings: Flow<HomeSettings> = context.novaDataStore.data.map { p ->
        HomeSettings(
            gridPreset = enumOrDefault(p[Keys.GRID_PRESET], GridPreset.G4X5),
            iconSizeDp = p[Keys.ICON_SIZE] ?: 56f,
            showLabels = p[Keys.SHOW_LABELS] ?: true,
            dockCount = (p[Keys.DOCK_COUNT] ?: 4).coerceIn(3, 5),
            pageCount = (p[Keys.PAGE_COUNT] ?: 2).coerceIn(1, 6),
            weatherCity = p[Keys.WEATHER_CITY] ?: "San Francisco",
            weatherManualTempC = p[Keys.WEATHER_MANUAL_TEMP] ?: 21,
            weatherManualCondition = p[Keys.WEATHER_MANUAL_COND] ?: "Clear Sky",
            weatherUseOnline = p[Keys.WEATHER_USE_ONLINE] ?: false,
            animationPreset = enumOrDefault(p[Keys.ANIMATION_PRESET], AnimationPreset.FLUID_SPRING),
            animationSpeed = (p[Keys.ANIMATION_SPEED] ?: 1.0f).coerceIn(0.5f, 1.8f),
            gestureSwipeUp = enumOrDefault(p[Keys.GESTURE_SWIPE_UP], GestureAction.OPEN_DRAWER),
            gestureSwipeDown = enumOrDefault(p[Keys.GESTURE_SWIPE_DOWN], GestureAction.EXPAND_NOTIFICATIONS),
            gestureDoubleTap = enumOrDefault(p[Keys.GESTURE_DOUBLE_TAP], GestureAction.OPEN_CONTROL_PANEL),
            gesturePinch = enumOrDefault(p[Keys.GESTURE_PINCH], GestureAction.OPEN_OVERVIEW),
            gestureLongPress = enumOrDefault(p[Keys.GESTURE_LONG_PRESS], GestureAction.OPEN_OVERVIEW),
            drawerSortMode = enumOrDefault(p[Keys.DRAWER_SORT], DrawerSortMode.ALPHABETICAL),
            drawerShowCategories = p[Keys.DRAWER_SHOW_CATEGORIES] ?: true,
            drawerShowSearchBar = p[Keys.DRAWER_SHOW_SEARCH] ?: true
        )
    }

    val statusBarConfig: Flow<StatusBarConfig> = context.novaDataStore.data.map { p ->
        val rawVisible = p[Keys.CC_VISIBLE_TILES]
        val visibleSet = if (rawVisible == null) {
            ControlTileType.defaultIds
        } else {
            rawVisible.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
        val rawOrder = p[Keys.CC_TILE_ORDER]
        val parsedOrder = if (rawOrder.isNullOrBlank()) {
            ControlTileType.defaultOrder
        } else {
            val saved = rawOrder.split(",").map { it.trim() }.filter { ControlTileType.fromId(it) != null }.distinct()
            saved + ControlTileType.defaultOrder.filter { it !in saved }
        }
        StatusBarConfig(
            enabled = p[Keys.SB_ENABLED] ?: true,
            showTime = p[Keys.SB_SHOW_TIME] ?: true,
            showDate = p[Keys.SB_SHOW_DATE] ?: false,
            showWifi = p[Keys.SB_SHOW_WIFI] ?: true,
            showMobileSignal = p[Keys.SB_SHOW_MOBILE_SIGNAL] ?: true,
            showNetworkType = p[Keys.SB_SHOW_NETWORK_TYPE] ?: true,
            showBatteryPercent = p[Keys.SB_SHOW_BATTERY_PERCENT] ?: true,
            showChargingIndicator = p[Keys.SB_SHOW_CHARGING_INDICATOR] ?: true,
            heightDp = (p[Keys.SB_HEIGHT_DP] ?: 38f).coerceIn(28f, 52f),
            enableLeftSwipeNotification = p[Keys.SB_LEFT_SWIPE_NOTIF] ?: true,
            enableRightSwipeControlCenter = p[Keys.SB_RIGHT_SWIPE_CC] ?: true,
            gestureSensitivity = (p[Keys.SB_GESTURE_SENSITIVITY] ?: 1.0f).coerceIn(0.5f, 1.8f),
            swipeDistanceDp = (p[Keys.SB_SWIPE_DISTANCE_DP] ?: 44f).coerceIn(24f, 96f),
            gestureAnimationSpeed = (p[Keys.SB_ANIMATION_SPEED] ?: 1.0f).coerceIn(0.5f, 1.8f),
            controlCenterGlassBackground = p[Keys.CC_GLASS_BACKGROUND] ?: true,
            controlCenterTileSize = enumOrDefault(p[Keys.CC_TILE_SIZE], ControlTileSize.MEDIUM),
            showBrightnessSlider = p[Keys.CC_SHOW_BRIGHTNESS] ?: true,
            showVolumeShortcut = p[Keys.CC_SHOW_VOLUME] ?: true,
            visibleControlTiles = visibleSet,
            tileOrder = parsedOrder
        )
    }

    val isInitialized: Flow<Boolean> = context.novaDataStore.data.map { it[Keys.INITIALIZED] ?: false }
    val previousBackupJson: Flow<String?> = context.novaDataStore.data.map { it[Keys.PREVIOUS_BACKUP_JSON] }

    suspend fun markInitialized() {
        context.novaDataStore.edit { it[Keys.INITIALIZED] = true }
    }

    suspend fun saveGlassConfig(config: GlassConfig) {
        context.novaDataStore.edit { p ->
            p[Keys.APPEARANCE_MODE] = config.appearanceMode.name
            p[Keys.GLASS_TRANSPARENCY] = config.glassTransparency
            p[Keys.BLUR_INTENSITY] = config.blurIntensity
            p[Keys.SURFACE_OPACITY] = config.surfaceOpacity
            p[Keys.CORNER_RADIUS] = config.cornerRadiusDp
            p[Keys.ACCENT_COLOR_HEX] = config.accentColorHex
            p[Keys.BACKGROUND_DIM] = config.backgroundDim
            p[Keys.BORDER_INTENSITY] = config.borderIntensity
            p[Keys.SHADOW_INTENSITY] = config.shadowIntensity
            p[Keys.CLOCK_FONT] = config.clockFontStyle.name
            p[Keys.WALLPAPER_ID] = config.wallpaperId
            if (config.customWallpaperUri != null) {
                p[Keys.CUSTOM_WALLPAPER_URI] = config.customWallpaperUri
            } else {
                p.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
        }
    }

    suspend fun saveHomeSettings(settings: HomeSettings) {
        context.novaDataStore.edit { p ->
            p[Keys.GRID_PRESET] = settings.gridPreset.name
            p[Keys.ICON_SIZE] = settings.iconSizeDp
            p[Keys.SHOW_LABELS] = settings.showLabels
            p[Keys.DOCK_COUNT] = settings.dockCount
            p[Keys.PAGE_COUNT] = settings.pageCount
            p[Keys.WEATHER_CITY] = settings.weatherCity
            p[Keys.WEATHER_MANUAL_TEMP] = settings.weatherManualTempC
            p[Keys.WEATHER_MANUAL_COND] = settings.weatherManualCondition
            p[Keys.WEATHER_USE_ONLINE] = settings.weatherUseOnline
            p[Keys.ANIMATION_PRESET] = settings.animationPreset.name
            p[Keys.ANIMATION_SPEED] = settings.animationSpeed
            p[Keys.GESTURE_SWIPE_UP] = settings.gestureSwipeUp.name
            p[Keys.GESTURE_SWIPE_DOWN] = settings.gestureSwipeDown.name
            p[Keys.GESTURE_DOUBLE_TAP] = settings.gestureDoubleTap.name
            p[Keys.GESTURE_PINCH] = settings.gesturePinch.name
            p[Keys.GESTURE_LONG_PRESS] = settings.gestureLongPress.name
            p[Keys.DRAWER_SORT] = settings.drawerSortMode.name
            p[Keys.DRAWER_SHOW_CATEGORIES] = settings.drawerShowCategories
            p[Keys.DRAWER_SHOW_SEARCH] = settings.drawerShowSearchBar
        }
    }

    suspend fun saveStatusBarConfig(config: StatusBarConfig) {
        context.novaDataStore.edit { p ->
            p[Keys.SB_ENABLED] = config.enabled
            p[Keys.SB_SHOW_TIME] = config.showTime
            p[Keys.SB_SHOW_DATE] = config.showDate
            p[Keys.SB_SHOW_WIFI] = config.showWifi
            p[Keys.SB_SHOW_MOBILE_SIGNAL] = config.showMobileSignal
            p[Keys.SB_SHOW_NETWORK_TYPE] = config.showNetworkType
            p[Keys.SB_SHOW_BATTERY_PERCENT] = config.showBatteryPercent
            p[Keys.SB_SHOW_CHARGING_INDICATOR] = config.showChargingIndicator
            p[Keys.SB_HEIGHT_DP] = config.heightDp.coerceIn(28f, 52f)
            p[Keys.SB_LEFT_SWIPE_NOTIF] = config.enableLeftSwipeNotification
            p[Keys.SB_RIGHT_SWIPE_CC] = config.enableRightSwipeControlCenter
            p[Keys.SB_GESTURE_SENSITIVITY] = config.gestureSensitivity.coerceIn(0.5f, 1.8f)
            p[Keys.SB_SWIPE_DISTANCE_DP] = config.swipeDistanceDp.coerceIn(24f, 96f)
            p[Keys.SB_ANIMATION_SPEED] = config.gestureAnimationSpeed.coerceIn(0.5f, 1.8f)
            p[Keys.CC_GLASS_BACKGROUND] = config.controlCenterGlassBackground
            p[Keys.CC_TILE_SIZE] = config.controlCenterTileSize.name
            p[Keys.CC_SHOW_BRIGHTNESS] = config.showBrightnessSlider
            p[Keys.CC_SHOW_VOLUME] = config.showVolumeShortcut
            p[Keys.CC_VISIBLE_TILES] = config.visibleControlTiles.joinToString(",")
            p[Keys.CC_TILE_ORDER] = config.tileOrder.joinToString(",")
        }
    }

    suspend fun savePreviousBackup(json: String) {
        context.novaDataStore.edit { it[Keys.PREVIOUS_BACKUP_JSON] = json }
    }

    suspend fun getGlassConfigSnapshot(): GlassConfig = glassConfig.first()
    suspend fun getHomeSettingsSnapshot(): HomeSettings = homeSettings.first()
    suspend fun getStatusBarConfigSnapshot(): StatusBarConfig = statusBarConfig.first()

    suspend fun resetAllKeepingBackup(backupJson: String) {
        context.novaDataStore.edit { p ->
            p.clear()
            p[Keys.INITIALIZED] = true
            p[Keys.PREVIOUS_BACKUP_JSON] = backupJson
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
