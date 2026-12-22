package com.novanex.novaui.customization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.ExpandableGlassSection
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSliderRow
import com.novanex.novaui.core.design.GlassSwitchRow
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ControlTileSize
import com.novanex.novaui.domain.models.ControlTileType
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.StatusBarConfig
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StatusBarSettingsSection(
    config: StatusBarConfig,
    glass: GlassConfig,
    onUpdateStatusBar: ((StatusBarConfig) -> StatusBarConfig) -> Unit,
    onUpdateGlass: ((GlassConfig) -> GlassConfig) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenNotificationCenter: () -> Unit
) {
    val g = LocalNovaGlass.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Quick preview / launch buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassActionChip(
                label = "Notifications",
                onClick = onOpenNotificationCenter,
                modifier = Modifier.weight(1f).testTag("sb_settings_open_notif")
            )
            GlassActionChip(
                label = "Control Center",
                onClick = onOpenControlCenter,
                modifier = Modifier.weight(1f).testTag("sb_settings_open_cc")
            )
        }

        // STATUS BAR
        ExpandableGlassSection(
            title = "Status Bar",
            subtitle = if (config.enabled) "Custom bar active · ${config.heightDp.roundToInt()} dp" else "System status bar active",
            icon = Icons.Rounded.SignalCellularAlt,
            initiallyExpanded = true
        ) {
            GlassSwitchRow(
                title = "Enable Custom Status Bar",
                subtitle = "Hides Android status bar while NOVA UI is active",
                checked = config.enabled,
                modifier = Modifier.testTag("sb_enabled_switch")
            ) { checked -> onUpdateStatusBar { it.copy(enabled = checked) } }

            GlassSwitchRow("Show Time", "Current clock on left side", config.showTime) { v ->
                onUpdateStatusBar { it.copy(showTime = v) }
            }
            GlassSwitchRow("Show Date", "Compact date beside clock", config.showDate) { v ->
                onUpdateStatusBar { it.copy(showDate = v) }
            }
            GlassSwitchRow("Show Wi-Fi", "Real Wi-Fi connection status", config.showWifi) { v ->
                onUpdateStatusBar { it.copy(showWifi = v) }
            }
            GlassSwitchRow("Show Mobile Signal", "Shown only when device reports signal", config.showMobileSignal) { v ->
                onUpdateStatusBar { it.copy(showMobileSignal = v) }
            }
            GlassSwitchRow("Show Network Type", "5G / 4G / 3G when available", config.showNetworkType) { v ->
                onUpdateStatusBar { it.copy(showNetworkType = v) }
            }
            GlassSwitchRow("Show Battery Percentage", "Real battery charge level", config.showBatteryPercent) { v ->
                onUpdateStatusBar { it.copy(showBatteryPercent = v) }
            }
            GlassSwitchRow("Show Charging Indicator", "Lightning icon while plugged in", config.showChargingIndicator) { v ->
                onUpdateStatusBar { it.copy(showChargingIndicator = v) }
            }
            GlassSliderRow(
                title = "Status Bar Height",
                valueLabel = "${config.heightDp.roundToInt()} dp",
                value = config.heightDp,
                valueRange = 28f..52f
            ) { v -> onUpdateStatusBar { it.copy(heightDp = v) } }
        }

        // SPLIT GESTURES
        ExpandableGlassSection(
            title = "Split Gestures",
            subtitle = "Left Notifications · Right Control Center",
            icon = Icons.Rounded.Gesture,
            initiallyExpanded = false
        ) {
            GlassSwitchRow(
                title = "Left Swipe Notification Center",
                subtitle = "Swipe down on left half of status bar",
                checked = config.enableLeftSwipeNotification
            ) { v -> onUpdateStatusBar { it.copy(enableLeftSwipeNotification = v) } }

            GlassSwitchRow(
                title = "Right Swipe Control Center",
                subtitle = "Swipe down on right half of status bar",
                checked = config.enableRightSwipeControlCenter
            ) { v -> onUpdateStatusBar { it.copy(enableRightSwipeControlCenter = v) } }

            GlassSliderRow(
                title = "Gesture Sensitivity",
                valueLabel = "${(config.gestureSensitivity * 100).roundToInt()}%",
                value = config.gestureSensitivity,
                valueRange = 0.5f..1.8f
            ) { v -> onUpdateStatusBar { it.copy(gestureSensitivity = v) } }

            GlassSliderRow(
                title = "Swipe Distance",
                valueLabel = "${config.swipeDistanceDp.roundToInt()} dp",
                value = config.swipeDistanceDp,
                valueRange = 24f..96f
            ) { v -> onUpdateStatusBar { it.copy(swipeDistanceDp = v) } }

            GlassSliderRow(
                title = "Gesture Animation Speed",
                valueLabel = String.format(Locale.US, "%.1fx", config.gestureAnimationSpeed),
                value = config.gestureAnimationSpeed,
                valueRange = 0.5f..1.8f
            ) { v -> onUpdateStatusBar { it.copy(gestureAnimationSpeed = v) } }
        }

        // CONTROL CENTER
        ExpandableGlassSection(
            title = "Control Center",
            subtitle = "${config.visibleControlTiles.size} tiles visible · ${config.controlCenterTileSize.label}",
            icon = Icons.Rounded.Tune,
            initiallyExpanded = false
        ) {
            GlassSwitchRow(
                title = "Glass Background",
                subtitle = "Translucent frosted control panel",
                checked = config.controlCenterGlassBackground
            ) { v -> onUpdateStatusBar { it.copy(controlCenterGlassBackground = v) } }

            GlassSwitchRow(
                title = "Brightness Slider",
                subtitle = "Display brightness row & shortcut",
                checked = config.showBrightnessSlider
            ) { v -> onUpdateStatusBar { it.copy(showBrightnessSlider = v) } }

            GlassSwitchRow(
                title = "Volume Shortcut",
                subtitle = "Media volume slider & sound panel",
                checked = config.showVolumeShortcut
            ) { v -> onUpdateStatusBar { it.copy(showVolumeShortcut = v) } }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Tile Size", style = MaterialTheme.typography.labelLarge, color = g.primaryText)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ControlTileSize.entries) { size ->
                    GlassActionChip(
                        label = size.label,
                        selected = config.controlCenterTileSize == size,
                        onClick = { onUpdateStatusBar { it.copy(controlCenterTileSize = size) } }
                    )
                }
            }
        }

        // TILE ARRANGEMENT & VISIBILITY
        ExpandableGlassSection(
            title = "Tile Visibility & Order",
            subtitle = "Toggle or reorder quick settings tiles",
            icon = Icons.Rounded.GridView,
            initiallyExpanded = false
        ) {
            val orderedTypes = config.tileOrder.mapNotNull { ControlTileType.fromId(it) }
            orderedTypes.forEachIndexed { index, tileType ->
                val isVisible = tileType.id in config.visibleControlTiles
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassSwitchRow(
                        title = tileType.label,
                        subtitle = if (isVisible) "Shown" else "Hidden",
                        checked = isVisible,
                        modifier = Modifier.weight(1f)
                    ) { checked ->
                        onUpdateStatusBar { cur ->
                            val next = cur.visibleControlTiles.toMutableSet()
                            if (checked) next.add(tileType.id) else next.remove(tileType.id)
                            cur.copy(visibleControlTiles = next)
                        }
                    }
                    Row {
                        IconButton(
                            enabled = index > 0,
                            onClick = {
                                onUpdateStatusBar { cur ->
                                    val list = cur.tileOrder.toMutableList()
                                    if (index > 0 && index < list.size) {
                                        val tmp = list[index - 1]
                                        list[index - 1] = list[index]
                                        list[index] = tmp
                                    }
                                    cur.copy(tileOrder = list)
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move ${tileType.label} up", tint = if (index > 0) g.accent else g.secondaryText.copy(alpha = 0.4f))
                        }
                        IconButton(
                            enabled = index < orderedTypes.lastIndex,
                            onClick = {
                                onUpdateStatusBar { cur ->
                                    val list = cur.tileOrder.toMutableList()
                                    if (index >= 0 && index < list.lastIndex) {
                                        val tmp = list[index + 1]
                                        list[index + 1] = list[index]
                                        list[index] = tmp
                                    }
                                    cur.copy(tileOrder = list)
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move ${tileType.label} down", tint = if (index < orderedTypes.lastIndex) g.accent else g.secondaryText.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        // APPEARANCE QUICK CONTROLS
        ExpandableGlassSection(
            title = "Glass Appearance",
            subtitle = glass.appearanceMode.label,
            icon = Icons.Rounded.AutoAwesome,
            initiallyExpanded = false
        ) {
            GlassSwitchRow(
                title = "Adaptive Theme",
                subtitle = "Match wallpaper tone automatically",
                checked = glass.appearanceMode == AppearanceMode.ADAPTIVE
            ) { adaptive ->
                onUpdateGlass {
                    it.copy(appearanceMode = if (adaptive) AppearanceMode.ADAPTIVE else AppearanceMode.DARK_AMOLED_GLASS)
                }
            }
            GlassSliderRow(
                title = "Glass Transparency",
                valueLabel = "${(glass.glassTransparency * 100).roundToInt()}%",
                value = glass.glassTransparency,
                valueRange = 0.35f..0.95f
            ) { v -> onUpdateGlass { it.copy(glassTransparency = v) } }
            GlassSliderRow(
                title = "Blur Intensity",
                valueLabel = "${(glass.blurIntensity * 100).roundToInt()}%",
                value = glass.blurIntensity,
                valueRange = 0f..1f
            ) { v -> onUpdateGlass { it.copy(blurIntensity = v) } }
            GlassSliderRow(
                title = "Corner Radius",
                valueLabel = "${glass.cornerRadiusDp.roundToInt()} dp",
                value = glass.cornerRadiusDp,
                valueRange = 12f..34f
            ) { v -> onUpdateGlass { it.copy(cornerRadiusDp = v) } }
            GlassSliderRow(
                title = "Background Dim",
                valueLabel = "${(glass.backgroundDim * 100).roundToInt()}%",
                value = glass.backgroundDim,
                valueRange = 0f..0.75f
            ) { v -> onUpdateGlass { it.copy(backgroundDim = v) } }
        }
    }
}
