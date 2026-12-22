package com.novanex.novaui.statusbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SignalCellular0Bar
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalCellularAlt1Bar
import androidx.compose.material.icons.rounded.SignalCellularAlt2Bar
import androidx.compose.material.icons.rounded.SignalWifi0Bar
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.StatusBarConfig
import com.novanex.novaui.gestures.NovaGestureConfig
import com.novanex.novaui.gestures.novaSplitStatusBarGesture

@Composable
fun NovaCustomStatusBar(
    status: NovaStatusBarState,
    config: StatusBarConfig,
    onLeftSwipeDown: () -> Unit,
    onRightSwipeDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val gestureConfig = NovaGestureConfig.fromStatusBarConfig(config)
    val barBg = if (g.isDark) {
        g.glassFill.copy(alpha = (g.glassFill.alpha * 0.45f).coerceIn(0.12f, 0.42f))
    } else {
        g.glassFill.copy(alpha = (g.glassFill.alpha * 0.55f).coerceIn(0.22f, 0.56f))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .height(config.heightDp.coerceIn(28f, 52f).dp)
            .novaSplitStatusBarGesture(
                config = gestureConfig,
                onLeftSwipeDown = onLeftSwipeDown,
                onRightSwipeDown = onRightSwipeDown
            )
            .padding(horizontal = 18.dp)
            .testTag("nova_custom_status_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT AREA: Time + optional Date (Swipe down here -> Notification Center)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .semantics { contentDescription = "Status bar left area. Swipe down for notifications." }
                    .testTag("nova_status_left_zone")
            ) {
                if (config.showTime && status.timeText.isNotBlank()) {
                    Text(
                        text = status.timeText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        ),
                        color = g.primaryText,
                        maxLines = 1
                    )
                }
                if (config.showDate && status.dateText.isNotBlank()) {
                    Text(
                        text = status.dateText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = g.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // RIGHT AREA: Connectivity + Battery (Swipe down here -> Control Center)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .semantics { contentDescription = "Status bar right area. Swipe down for control center." }
                    .testTag("nova_status_right_zone")
            ) {
                if (status.isAirplaneMode) {
                    Icon(
                        imageVector = Icons.Rounded.AirplanemodeActive,
                        contentDescription = "Airplane mode enabled",
                        tint = g.primaryText,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    if (config.showNetworkType && status.networkTypeLabel.isNotBlank() && !status.isWifiConnected) {
                        Text(
                            text = status.networkTypeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = g.primaryText,
                            maxLines = 1
                        )
                    }

                    if (config.showMobileSignal && status.hasSimCard && status.mobileSignalLevel != null) {
                        val mobileIcon = when (status.mobileSignalLevel) {
                            0 -> Icons.Rounded.SignalCellular0Bar
                            1 -> Icons.Rounded.SignalCellularAlt1Bar
                            2 -> Icons.Rounded.SignalCellularAlt2Bar
                            3 -> Icons.Rounded.SignalCellularAlt
                            else -> Icons.Rounded.SignalCellular4Bar
                        }
                        Icon(
                            imageVector = mobileIcon,
                            contentDescription = "Mobile signal level ${status.mobileSignalLevel} of 4",
                            tint = g.primaryText,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    if (config.showWifi && status.isWifiConnected) {
                        val wifiIcon = when (status.wifiSignalLevel) {
                            0 -> Icons.Rounded.SignalWifi0Bar
                            else -> Icons.Rounded.Wifi
                        }
                        Icon(
                            imageVector = wifiIcon,
                            contentDescription = "Wi-Fi connected",
                            tint = g.primaryText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Battery indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (config.showChargingIndicator && status.isBatteryCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Charging",
                            tint = g.success,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (config.showBatteryPercent) {
                        Text(
                            text = "${status.batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = g.primaryText,
                            maxLines = 1
                        )
                    }
                    BatteryPillIcon(
                        percent = status.batteryPercent,
                        isCharging = status.isBatteryCharging && config.showChargingIndicator,
                        borderColor = g.primaryText.copy(alpha = 0.55f),
                        fillColor = when {
                            status.isBatteryCharging && config.showChargingIndicator -> g.success
                            status.batteryPercent <= 15 -> Color(0xFFE05A5A)
                            else -> g.primaryText
                        }
                    )
                }
            }
        }

        // Subtle center split handle indicator (purely decorative)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        ) {
            if (config.enableLeftSwipeNotification) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(g.primaryText.copy(alpha = 0.16f))
                )
            }
            if (config.enableRightSwipeControlCenter) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(g.accent.copy(alpha = 0.30f))
                )
            }
        }
    }
}

@Composable
private fun BatteryPillIcon(
    percent: Int,
    isCharging: Boolean,
    borderColor: Color,
    fillColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(borderColor.copy(alpha = 0.22f))
                .padding(1.5.dp)
        ) {
            val fraction = (percent / 100f).coerceIn(0.08f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(7.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(fillColor)
                    .align(Alignment.CenterStart)
            )
        }
        Spacer(modifier = Modifier.width(1.dp))
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(borderColor)
        )
    }
}
