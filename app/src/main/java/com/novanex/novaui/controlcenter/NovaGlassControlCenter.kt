package com.novanex.novaui.controlcenter

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ControlTileType
import com.novanex.novaui.domain.models.StatusBarConfig
import com.novanex.novaui.gestures.NovaGestureConfig
import com.novanex.novaui.gestures.novaPanelVerticalGestures
import com.novanex.novaui.statusbar.NovaStatusBarState
import kotlin.math.roundToInt

@Composable
fun NovaGlassControlCenter(
    uiState: NovaControlCenterUiState,
    statusBarState: NovaStatusBarState,
    statusBarConfig: StatusBarConfig,
    currentAppearanceMode: AppearanceMode,
    backgroundDim: Float,
    onTileClick: (ControlTileType) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onBrightnessChangeFinished: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSoundPanel: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onToggleExpandFullHeight: (Boolean) -> Unit,
    onSwitchToNotifications: () -> Unit,
    onRefresh: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    LaunchedEffect(currentAppearanceMode) { onRefresh() }

    val g = LocalNovaGlass.current
    val gestureConfig = NovaGestureConfig.fromStatusBarConfig(statusBarConfig)
    val useGlass = statusBarConfig.controlCenterGlassBackground
    val dimAlpha = (backgroundDim + 0.30f).coerceIn(0.28f, 0.72f)

    // Order and filter tiles according to user customization
    val tileMap = uiState.tiles.associateBy { it.type.id }
    val orderedVisibleTiles = statusBarConfig.tileOrder
        .filter { it in statusBarConfig.visibleControlTiles }
        .mapNotNull { tileMap[it] }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = dimAlpha))
            .clickable(onClick = onClose)
            .windowInsetsPadding(if (statusBarConfig.enabled) WindowInsets.displayCutout else WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("nova_glass_control_center")
    ) {
        val panelModifier = Modifier
            .fillMaxWidth()
            .then(if (uiState.isExpandedFullHeight) Modifier.fillMaxHeight() else Modifier)
            .animateContentSize(animationSpec = tween(gestureConfig.panelAnimationDurationMs))
            .align(Alignment.TopCenter)
            .clickable(enabled = false) {}

        val panelContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag Handle Header (swipe up closes; swipe down expands full height)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .novaPanelVerticalGestures(
                            config = gestureConfig,
                            onSwipeUpClose = onClose,
                            onSwipeDownExpand = { onToggleExpandFullHeight(true) }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(g.primaryText.copy(alpha = 0.24f))
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = statusBarState.timeText.ifBlank { "Control Center" },
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = g.primaryText
                                )
                                Text(
                                    text = statusBarState.activeNetworkSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = g.accent
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (statusBarState.isBatteryCharging) {
                                        Icons.Rounded.BatteryChargingFull
                                    } else {
                                        Icons.Rounded.BatteryStd
                                    },
                                    contentDescription = null,
                                    tint = if (statusBarState.isBatteryCharging) g.success else g.secondaryText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${statusBarState.batteryPercent}% · ${statusBarState.batteryStatusText.ifBlank { "Battery" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = g.secondaryText
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CircularGlassIconButton(
                                icon = if (uiState.isExpandedFullHeight) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (uiState.isExpandedFullHeight) "Compact control center" else "Expand control center",
                                onClick = { onToggleExpandFullHeight(!uiState.isExpandedFullHeight) },
                                modifier = Modifier.testTag("cc_expand_button")
                            )
                            CircularGlassIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close control center",
                                onClick = onClose,
                                modifier = Modifier.testTag("cc_close_button")
                            )
                        }
                    }
                }

                // Quick action row: switch to Notification Center or open OS Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionChip(
                        label = "Notifications",
                        icon = Icons.Rounded.Notifications,
                        onClick = onSwitchToNotifications,
                        modifier = Modifier.weight(1f).testTag("cc_switch_to_notifications")
                    )
                    GlassActionChip(
                        label = "Settings",
                        icon = Icons.Rounded.Settings,
                        onClick = onOpenSystemSettings,
                        modifier = Modifier.weight(0.85f).testTag("cc_open_system_settings")
                    )
                }

                // Responsive 2-column tile grid
                val chunked = orderedVisibleTiles.chunked(2)
                if (chunked.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunked.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { tile ->
                                    NovaControlTileCard(
                                        title = tile.title,
                                        subtitle = tile.subtitle,
                                        icon = tileIcon(tile.type, g.isDark),
                                        isActive = tile.isActive,
                                        isAvailable = tile.isAvailable,
                                        tileSize = statusBarConfig.controlCenterTileSize,
                                        useGlassSurface = useGlass,
                                        onClick = { onTileClick(tile.type) },
                                        modifier = Modifier.weight(1f).testTag("cc_tile_${tile.type.id}")
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Brightness slider
                if (statusBarConfig.showBrightnessSlider) {
                    GlassSurface(cornerRadius = g.innerCornerRadius) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, tint = g.accent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Brightness", color = g.primaryText, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = "${(uiState.brightnessFraction * 100).roundToInt()}%",
                                    color = g.accent,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Slider(
                                value = uiState.brightnessFraction,
                                onValueChange = onBrightnessChange,
                                onValueChangeFinished = onBrightnessChangeFinished,
                                valueRange = 0.05f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = g.accent,
                                    activeTrackColor = g.accent,
                                    inactiveTrackColor = g.glassBorder
                                )
                            )
                            Text(
                                text = if (uiState.canWriteBrightness) {
                                    "Adjusts system screen brightness · Tap for Display Settings"
                                } else {
                                    "Tap to adjust in Android Display Settings"
                                },
                                color = g.secondaryText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.clickable(onClick = onOpenDisplaySettings)
                            )
                        }
                    }
                }

                // Volume slider & sound settings shortcut
                if (statusBarConfig.showVolumeShortcut) {
                    GlassSurface(cornerRadius = g.innerCornerRadius) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = g.accent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Media Volume", color = g.primaryText, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = "${(uiState.volumeFraction * 100).roundToInt()}%",
                                    color = g.accent,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Slider(
                                value = uiState.volumeFraction,
                                onValueChange = onVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = g.accent,
                                    activeTrackColor = g.accent,
                                    inactiveTrackColor = g.glassBorder
                                )
                            )
                            Text(
                                text = "Open Android Volume & Sound panel",
                                color = g.secondaryText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.clickable(onClick = onOpenSoundPanel)
                            )
                        }
                    }
                }

                Text(
                    text = "Restricted Android controls open the native system panel for security.",
                    style = MaterialTheme.typography.labelSmall,
                    color = g.secondaryText.copy(alpha = 0.85f),
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        }

        if (useGlass) {
            GlassSurface(
                strong = true,
                cornerRadius = g.cornerRadius + 4.dp,
                modifier = panelModifier
            ) {
                panelContent()
            }
        } else {
            val solidColor = if (g.isDark) Color(0xFF13161D) else Color(0xFFF3F6FB)
            Box(
                modifier = panelModifier
                    .clip(RoundedCornerShape(g.cornerRadius + 4.dp))
                    .background(solidColor)
            ) {
                panelContent()
            }
        }
    }
}

private fun tileIcon(type: ControlTileType, isDark: Boolean): ImageVector = when (type) {
    ControlTileType.WIFI -> Icons.Rounded.Wifi
    ControlTileType.BLUETOOTH -> Icons.Rounded.Bluetooth
    ControlTileType.AIRPLANE -> Icons.Rounded.AirplanemodeActive
    ControlTileType.MOBILE_DATA -> Icons.Rounded.SignalCellularAlt
    ControlTileType.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    ControlTileType.AUTO_ROTATE -> Icons.Rounded.ScreenRotation
    ControlTileType.DARK_MODE -> if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode
    ControlTileType.BATTERY_SAVER -> Icons.Rounded.BatterySaver
    ControlTileType.LOCATION -> Icons.Rounded.LocationOn
    ControlTileType.DISPLAY_SETTINGS -> Icons.Rounded.DisplaySettings
}
