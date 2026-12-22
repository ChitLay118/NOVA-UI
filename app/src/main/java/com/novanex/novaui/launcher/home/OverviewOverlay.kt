package com.novanex.novaui.launcher.home

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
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
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.LauncherOverlay
import com.novanex.novaui.launcher.LauncherUiState

@Composable
fun OverviewOverlay(
    state: LauncherUiState,
    onJumpToPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onEnterEditMode: () -> Unit,
    onOpenOverlay: (LauncherOverlay) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val g = LocalNovaGlass.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            strong = true,
            cornerRadius = 32.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Home Overview", style = MaterialTheme.typography.headlineMedium, color = g.primaryText)
                    CircularGlassIconButton(Icons.Rounded.Close, "Close overview", onClose)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.homeSettings.pageCount) { page ->
                        val shortcutCount = state.shortcuts.count { it.pageIndex == page }
                        val widgetCount = state.widgets.count { it.pageIndex == page }
                        val isActive = page == state.activePage
                        GlassSurface(
                            accentGlow = isActive,
                            cornerRadius = 20.dp,
                            modifier = Modifier
                                .size(width = 128.dp, height = 160.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    onJumpToPage(page)
                                    onClose()
                                }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Page ${page + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isActive) g.accent else g.primaryText
                                )
                                Column {
                                    Text("$widgetCount widgets", style = MaterialTheme.typography.labelSmall, color = g.secondaryText)
                                    Text("$shortcutCount apps", style = MaterialTheme.typography.labelSmall, color = g.secondaryText)
                                }
                            }
                        }
                    }

                    if (state.homeSettings.pageCount < 6) {
                        item {
                            GlassSurface(
                                cornerRadius = 20.dp,
                                modifier = Modifier
                                    .size(width = 110.dp, height = 160.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onAddPage)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add page", tint = g.accent, modifier = Modifier.size(30.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Add Page", style = MaterialTheme.typography.labelLarge, color = g.primaryText)
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassActionChip("Edit Grid", Icons.Rounded.Edit, onClick = {
                        onEnterEditMode()
                        onClose()
                    }, modifier = Modifier.weight(1f))
                    GlassActionChip("Widgets", Icons.Rounded.Widgets, onClick = {
                        onOpenOverlay(LauncherOverlay.WidgetPicker)
                    }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassActionChip("Wallpaper", Icons.Rounded.Wallpaper, onClick = {
                        onOpenOverlay(LauncherOverlay.WallpaperPicker)
                    }, modifier = Modifier.weight(1f))
                    GlassActionChip("Customize", Icons.Rounded.Palette, onClick = {
                        onOpenOverlay(LauncherOverlay.Customization)
                    }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
