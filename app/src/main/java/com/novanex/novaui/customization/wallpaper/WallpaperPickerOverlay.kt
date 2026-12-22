package com.novanex.novaui.customization.wallpaper

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.design.GlassSwitchRow
import com.novanex.novaui.core.design.ProceduralWallpaperCanvas
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.NovaWallpapers

@Composable
fun WallpaperPickerOverlay(
    selectedWallpaperId: String,
    hasCustomWallpaper: Boolean,
    onSelectBuiltIn: (String, Boolean) -> Unit,
    onSelectCustomUri: (Uri, Boolean) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val g = LocalNovaGlass.current
    var applySystemToo by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSelectCustomUri(uri, applySystemToo)
        }
    }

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
                    Text("Wallpaper Studio", style = MaterialTheme.typography.headlineMedium, color = g.primaryText)
                    Text("NOVANEX gallery & Photo Picker", style = MaterialTheme.typography.labelSmall, color = g.secondaryText)
                }
                CircularGlassIconButton(Icons.Rounded.Close, "Close wallpaper picker", onClose)
            }

            Spacer(modifier = Modifier.height(12.dp))

            GlassSurface(cornerRadius = g.innerCornerRadius) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("pick_custom_wallpaper_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pick Photo from Gallery")
                    }
                    GlassSwitchRow(
                        title = "Also apply to System Wallpaper",
                        subtitle = "Updates Android WallpaperManager when selecting",
                        checked = applySystemToo,
                        onCheckedChange = { applySystemToo = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(NovaWallpapers.all, key = { it.id }) { wp ->
                    val isSelected = !hasCustomWallpaper && selectedWallpaperId == wp.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) g.accent else g.glassBorder,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectBuiltIn(wp.id, applySystemToo) }
                    ) {
                        ProceduralWallpaperCanvas(wallpaper = wp, modifier = Modifier.fillMaxSize())
                        if (isSelected) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(g.accent)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = g.onAccent, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.42f))
                                .padding(10.dp)
                        ) {
                            Text(wp.title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text(wp.subtitle, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
