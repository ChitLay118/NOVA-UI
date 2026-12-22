package com.novanex.novaui.widgets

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.SmartWidgetType
import com.novanex.novaui.widgets.androidwidgets.AvailableWidgetProvider

@Composable
fun WidgetPickerOverlay(
    providers: List<AvailableWidgetProvider>,
    onAddSmartWidget: (SmartWidgetType) -> Unit,
    onRequestAndroidWidget: (AvailableWidgetProvider) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val g = LocalNovaGlass.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (g.isDark) Color(0xF50B0E14) else Color(0xF5EFF3F9))
            .clickable(enabled = false) {}
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Widgets", style = MaterialTheme.typography.headlineMedium, color = g.primaryText)
                    Text("NOVANEX Smart & Android App Widgets", style = MaterialTheme.typography.labelSmall, color = g.secondaryText)
                }
                CircularGlassIconButton(Icons.Rounded.Close, "Close widget picker", onClose)
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        text = "NOVANEX SMART WIDGETS",
                        style = MaterialTheme.typography.labelLarge,
                        color = g.accent,
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                    )
                }
                items(SmartWidgetType.entries) { type ->
                    GlassSurface(
                        cornerRadius = g.innerCornerRadius,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(g.innerCornerRadius))
                            .clickable { onAddSmartWidget(type) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null, tint = g.accent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(type.label, color = g.primaryText, style = MaterialTheme.typography.titleMedium)
                                Text("Built-in Glass Widget (${type.defaultColSpan}×${type.defaultRowSpan})", color = g.secondaryText, style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.Rounded.Add, contentDescription = "Add widget", tint = g.accent)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ANDROID APP WIDGETS (${providers.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = g.accent,
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                    )
                }

                if (providers.isEmpty()) {
                    item {
                        GlassSurface(cornerRadius = g.innerCornerRadius) {
                            Text(
                                text = "No third-party Android AppWidget providers reported on this device.",
                                color = g.secondaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(providers, key = { "${it.providerPackage}/${it.providerClass}" }) { provider ->
                        GlassSurface(
                            cornerRadius = g.innerCornerRadius,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(g.innerCornerRadius))
                                .clickable { onRequestAndroidWidget(provider) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(provider.label, color = g.primaryText, style = MaterialTheme.typography.titleMedium)
                                    Text(provider.providerPackage, color = g.secondaryText, style = MaterialTheme.typography.labelSmall)
                                }
                                Icon(Icons.Rounded.Add, contentDescription = "Add Android widget", tint = g.primaryText)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}
