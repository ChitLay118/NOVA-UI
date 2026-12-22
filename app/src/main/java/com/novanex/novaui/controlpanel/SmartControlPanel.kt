package com.novanex.novaui.controlpanel

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.BatterySnapshot
import com.novanex.novaui.services.DeviceTelemetryService
import kotlin.math.roundToInt

@Composable
fun SmartControlPanelOverlay(
    battery: BatterySnapshot,
    currentMode: AppearanceMode,
    telemetry: DeviceTelemetryService,
    onCycleThemeMode: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val g = LocalNovaGlass.current
    var volume by remember { mutableFloatStateOf(telemetry.getMediaVolumeFraction()) }
    var brightness by remember { mutableFloatStateOf(telemetry.readSystemBrightnessFraction()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        GlassSurface(
            strong = true,
            cornerRadius = g.cornerRadius + 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Control Center",
                            style = MaterialTheme.typography.headlineMedium,
                            color = g.primaryText
                        )
                        Text(
                            text = "NOVANEX Smart Glass Panel",
                            style = MaterialTheme.typography.labelSmall,
                            color = g.secondaryText
                        )
                    }
                    CircularGlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close control panel",
                        onClick = onClose,
                        modifier = Modifier.testTag("cp_close_button")
                    )
                }

                // Connectivity Shortcut Tiles
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ControlTile(
                        title = "Wi-Fi",
                        subtitle = "Panel",
                        icon = Icons.Rounded.Wifi,
                        highlighted = true,
                        onClick = { telemetry.openWifiPanel() },
                        modifier = Modifier.weight(1f).testTag("cp_wifi_tile")
                    )
                    ControlTile(
                        title = "Bluetooth",
                        subtitle = "Settings",
                        icon = Icons.Rounded.Bluetooth,
                        highlighted = false,
                        onClick = { telemetry.openBluetoothSettings() },
                        modifier = Modifier.weight(1f).testTag("cp_bluetooth_tile")
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ControlTile(
                        title = "Airplane",
                        subtitle = "Settings",
                        icon = Icons.Rounded.AirplanemodeActive,
                        highlighted = false,
                        onClick = { telemetry.openAirplaneSettings() },
                        modifier = Modifier.weight(1f).testTag("cp_airplane_tile")
                    )
                    ControlTile(
                        title = currentMode.label.substringBefore(" "),
                        subtitle = "Tap to cycle",
                        icon = if (g.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        highlighted = true,
                        onClick = onCycleThemeMode,
                        modifier = Modifier.weight(1f).testTag("cp_theme_tile")
                    )
                }

                // Volume Slider (Real AudioManager control)
                GlassSurface(cornerRadius = g.innerCornerRadius) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Media Volume", color = g.primaryText, style = MaterialTheme.typography.titleMedium)
                            }
                            Text("${(volume * 100).roundToInt()}%", color = g.accent, style = MaterialTheme.typography.labelLarge)
                        }
                        Slider(
                            value = volume,
                            onValueChange = {
                                volume = it
                                telemetry.setMediaVolumeFraction(it)
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = g.accent,
                                activeTrackColor = g.accent,
                                inactiveTrackColor = g.glassBorder
                            )
                        )
                        Text(
                            text = "Tap here to open Android volume panel",
                            color = g.secondaryText,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.clickable { telemetry.openSoundPanel() }.padding(top = 2.dp)
                        )
                    }
                }

                // Brightness Control (Honest Settings panel shortcut when write access restricted)
                GlassSurface(cornerRadius = g.innerCornerRadius) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { telemetry.openDisplaySettings() }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Display Brightness", color = g.primaryText, style = MaterialTheme.typography.titleMedium)
                            }
                            Text("${(brightness * 100).roundToInt()}%", color = g.accent, style = MaterialTheme.typography.labelLarge)
                        }
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            onValueChangeFinished = { telemetry.openDisplaySettings() },
                            colors = SliderDefaults.colors(
                                thumbColor = g.accent,
                                activeTrackColor = g.accent,
                                inactiveTrackColor = g.glassBorder
                            )
                        )
                        Text(
                            text = if (telemetry.canWriteSystemSettings()) "Opens Display Settings" else "Android restricts direct brightness writes — tap to adjust in Display Settings.",
                            color = g.secondaryText,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                // Battery + System Settings Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassSurface(
                        cornerRadius = g.innerCornerRadius,
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(g.innerCornerRadius))
                            .clickable { telemetry.openBatterySettings() }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                    contentDescription = null,
                                    tint = if (battery.isCharging) g.success else g.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${battery.percent}%", color = g.primaryText, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (battery.percent / 100f).coerceIn(0f, 1f) },
                                color = if (battery.isCharging) g.success else g.accent,
                                trackColor = g.glassBorder,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier.fillMaxWidth().height(5.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(battery.statusText, color = g.secondaryText, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    ControlTile(
                        title = "Settings",
                        subtitle = "Android OS",
                        icon = Icons.Rounded.Settings,
                        highlighted = false,
                        onClick = { telemetry.openSystemSettings() },
                        modifier = Modifier.weight(1f).testTag("cp_system_settings_tile")
                    )
                }

                Text(
                    text = "System panels are launched natively where Android restricts third-party direct toggles.",
                    style = MaterialTheme.typography.labelSmall,
                    color = g.secondaryText.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun ControlTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    GlassSurface(
        accentGlow = highlighted,
        cornerRadius = g.innerCornerRadius,
        modifier = modifier
            .clip(RoundedCornerShape(g.innerCornerRadius))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (highlighted) g.accent else g.glassFillStrong)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (highlighted) g.onAccent else g.primaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, color = g.primaryText, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = g.secondaryText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
