package com.novanex.novaui.widgets

import android.appwidget.AppWidgetHostView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.BatterySnapshot
import com.novanex.novaui.domain.models.PlacedWidget
import com.novanex.novaui.domain.models.SmartWidgetType
import com.novanex.novaui.domain.models.WeatherSnapshot
import com.novanex.novaui.widgets.androidwidgets.NovaAppWidgetManager
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PlacedWidgetCard(
    widget: PlacedWidget,
    battery: BatterySnapshot,
    weather: WeatherSnapshot,
    editMode: Boolean,
    widgetManager: NovaAppWidgetManager,
    onWeatherClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onResize: (Int, Int) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    Box(modifier = modifier.fillMaxWidth()) {
        if (widget.isAndroidAppWidget) {
            AndroidAppWidgetHostCard(
                appWidgetId = widget.appWidgetId,
                label = widget.label,
                rowSpan = widget.rowSpan,
                widgetManager = widgetManager
            )
        } else {
            when (widget.smartType) {
                SmartWidgetType.CLOCK -> SmartClockWidget()
                SmartWidgetType.WEATHER -> SmartWeatherWidget(weather = weather, onClick = onWeatherClick)
                SmartWidgetType.BATTERY -> SmartBatteryWidget(battery = battery, onClick = onBatteryClick)
                SmartWidgetType.CALENDAR -> SmartCalendarWidget()
                null -> Unit
            }
        }

        if (editMode) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(g.glassFillStrong)
            ) {
                IconButton(
                    onClick = { onResize((widget.colSpan - 1).coerceAtLeast(2), widget.rowSpan) },
                    modifier = Modifier.testTag("widget_shrink_${widget.id}")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Shrink widget", tint = g.primaryText, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = { onResize(widget.colSpan, (widget.rowSpan + 1).coerceAtMost(3)) },
                    modifier = Modifier.testTag("widget_grow_${widget.id}")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Expand widget", tint = g.primaryText, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("widget_remove_${widget.id}")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove widget", tint = g.danger, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun SmartClockWidget(
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            tick = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val now = remember(tick) { LocalDateTime.now() }
    val timeText = remember(now) { now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())) }
    val dayDateText = remember(now) { now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = g.clockFont,
                fontSize = 64.sp,
                lineHeight = 68.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2.2).sp
            ),
            color = g.primaryText,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(g.accent)
            )
            Text(
                text = dayDateText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                color = g.secondaryText
            )
        }
    }
}

@Composable
fun SmartWeatherWidget(
    weather: WeatherSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(g.innerCornerRadius))
            .clickable(onClick = onClick)
            .testTag("smart_weather_widget"),
        cornerRadius = g.innerCornerRadius
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${weather.tempC}°",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = g.clockFont,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = g.primaryText
                )
                Text(
                    text = weather.city,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                    color = g.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = weather.condition,
                    style = MaterialTheme.typography.labelSmall,
                    color = g.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(g.accent.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = if (weather.condition.contains("clear", ignoreCase = true) ||
                        weather.condition.contains("sun", ignoreCase = true)
                    ) {
                        Icons.Rounded.WbSunny
                    } else {
                        Icons.Rounded.Cloud
                    },
                    contentDescription = "Weather",
                    tint = g.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SmartBatteryWidget(
    battery: BatterySnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val fraction = (battery.percent / 100f).coerceIn(0f, 1f)
    val statusColor = when {
        battery.isCharging -> g.success
        battery.percent <= 20 -> g.danger
        else -> g.accent
    }

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(g.innerCornerRadius))
            .clickable(onClick = onClick)
            .testTag("smart_battery_widget"),
        cornerRadius = g.innerCornerRadius
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${battery.percent}%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = g.clockFont,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = g.primaryText
                )
                Icon(
                    imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery",
                    tint = statusColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                color = statusColor,
                trackColor = g.glassBorder,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
            )
            Text(
                text = battery.statusText,
                style = MaterialTheme.typography.labelSmall,
                color = g.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SmartCalendarWidget(
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val now = remember { LocalDateTime.now() }
    val dayTitle = remember(now) { now.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())) }
    val weekNum = remember(now) { now.format(DateTimeFormatter.ofPattern("'Week' w · yyyy", Locale.getDefault())) }

    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = g.innerCornerRadius
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(g.accent.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Calendar",
                    tint = g.accent,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = g.primaryText
                )
                Text(
                    text = weekNum,
                    style = MaterialTheme.typography.labelSmall,
                    color = g.secondaryText
                )
            }
        }
    }
}

@Composable
fun AndroidAppWidgetHostCard(
    appWidgetId: Int,
    label: String,
    rowSpan: Int,
    widgetManager: NovaAppWidgetManager,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val hostHeight = (rowSpan.coerceIn(1, 3) * 92).dp

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(hostHeight),
        cornerRadius = g.innerCornerRadius
    ) {
        val hostView: AppWidgetHostView? = remember(appWidgetId) {
            if (appWidgetId >= 0) widgetManager.createHostView(appWidgetId) else null
        }
        if (hostView != null) {
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        (hostView.parent as? ViewGroup)?.removeView(hostView)
                        addView(hostView)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(hostHeight)
                    .padding(6.dp)
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(hostHeight)
                    .padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = g.glassFillStrong
                ) {
                    Text(
                        text = if (label.isNotBlank()) "$label (Rebind required)" else "Widget unavailable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.secondaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
