package com.novanex.novaui.customization

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novanex.novaui.BuildConfig
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.ExpandableGlassSection
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSliderRow
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.design.GlassSwitchRow
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.AnimationPreset
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ClockFontStyle
import com.novanex.novaui.domain.models.DrawerSortMode
import com.novanex.novaui.domain.models.GestureAction
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.GridPreset
import com.novanex.novaui.domain.models.HomeSettings
import com.novanex.novaui.domain.models.NovaAccentPresets
import com.novanex.novaui.domain.models.StatusBarConfig
import com.novanex.novaui.launcher.LauncherUiState
import kotlin.math.roundToInt

private enum class CustomTab(val label: String) {
    APPEARANCE("Appearance"),
    STATUS_BAR("Status Bar"),
    HOME("Home"),
    DRAWER("Drawer"),
    GESTURES("Gestures"),
    BACKUP("Backup"),
    ABOUT("About")
}

@Composable
fun CustomizationCenterOverlay(
    state: LauncherUiState,
    onUpdateGlass: ((GlassConfig) -> GlassConfig) -> Unit,
    onUpdateHome: ((HomeSettings) -> HomeSettings) -> Unit,
    onUpdateStatusBar: ((StatusBarConfig) -> StatusBarConfig) -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: (String) -> Unit,
    onRestorePrevious: () -> Unit,
    onResetLauncher: () -> Unit,
    onOpenDefaultLauncherPicker: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val g = LocalNovaGlass.current
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(CustomTab.APPEARANCE) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val backdropColor = if (g.isDark) Color(0xF50B0E14) else Color(0xF5EFF3F9)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
            .clickable(enabled = false) {}
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Customization", style = MaterialTheme.typography.headlineMedium, color = g.primaryText)
                    Text("NOVANEX Glass Studio", style = MaterialTheme.typography.labelSmall, color = g.secondaryText)
                }
                CircularGlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close customization center",
                    onClick = onClose,
                    modifier = Modifier.testTag("custom_close_button")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CustomTab.entries) { tab ->
                    GlassActionChip(
                        label = tab.label,
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        modifier = Modifier.testTag("custom_tab_${tab.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    CustomTab.APPEARANCE -> AppearanceSection(
                        glass = state.glassConfig,
                        onUpdateGlass = onUpdateGlass,
                        onOpenWallpapers = onOpenWallpapers
                    )
                    CustomTab.STATUS_BAR -> StatusBarSettingsSection(
                        config = state.statusBarConfig,
                        glass = state.glassConfig,
                        onUpdateStatusBar = onUpdateStatusBar,
                        onUpdateGlass = onUpdateGlass,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenNotificationCenter = onOpenNotificationCenter
                    )
                    CustomTab.HOME -> HomeSection(
                        settings = state.homeSettings,
                        onUpdateHome = onUpdateHome,
                        onOpenWidgets = onOpenWidgets,
                        onOpenNotificationCenter = onOpenNotificationCenter,
                        onAddPage = onAddPage,
                        onRemovePage = onRemovePage
                    )
                    CustomTab.DRAWER -> DrawerSection(
                        settings = state.homeSettings,
                        onUpdateHome = onUpdateHome
                    )
                    CustomTab.GESTURES -> GesturesAndAnimationsSection(
                        settings = state.homeSettings,
                        onUpdateHome = onUpdateHome
                    )
                    CustomTab.BACKUP -> BackupSection(
                        exportedJson = state.lastExportedJson,
                        hasPrevious = state.hasPreviousBackup,
                        onExport = onExportBackup,
                        onOpenImport = { showImportDialog = true },
                        onRestorePrevious = onRestorePrevious,
                        onResetClick = { showResetConfirm = true },
                        onCopyExport = { json ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("NOVA UI Backup", json))
                            onCopyMessage("Backup JSON copied to clipboard.")
                        }
                    )
                    CustomTab.ABOUT -> AboutSection(
                        isDefaultLauncher = state.isDefaultLauncher,
                        installedCount = state.installedApps.size,
                        onOpenDefaultLauncherPicker = onOpenDefaultLauncherPicker
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Configuration JSON") },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("Paste NOVA UI backup JSON") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onImportBackup(jsonInput); showImportDialog = false }) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset NOVA UI?") },
            text = { Text("Restores default layout, widgets, and glass settings. A snapshot of your current config is kept automatically.") },
            confirmButton = {
                Button(onClick = { onResetLauncher(); showResetConfirm = false }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AppearanceSection(
    glass: GlassConfig,
    onUpdateGlass: ((GlassConfig) -> GlassConfig) -> Unit,
    onOpenWallpapers: () -> Unit
) {
    val g = LocalNovaGlass.current
    ExpandableGlassSection(
        title = "Theme & Accent",
        subtitle = "${glass.appearanceMode.label} · Accent swatch",
        icon = Icons.Rounded.Palette,
        initiallyExpanded = true
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(AppearanceMode.entries) { mode ->
                GlassActionChip(
                    label = mode.label,
                    selected = glass.appearanceMode == mode,
                    onClick = { onUpdateGlass { it.copy(appearanceMode = mode) } }
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(NovaAccentPresets.colors) { (_, hex) ->
                val selected = glass.accentColorHex == hex
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) g.primaryText else g.glassBorder,
                            shape = CircleShape
                        )
                        .clickable { onUpdateGlass { it.copy(accentColorHex = hex) } }
                )
            }
        }
        GlassActionChip(
            label = "Wallpaper Studio",
            icon = Icons.Rounded.Wallpaper,
            onClick = onOpenWallpapers,
            modifier = Modifier.fillMaxWidth().testTag("custom_open_wallpapers")
        )
    }

    ExpandableGlassSection(
        title = "Glass Material Physics",
        subtitle = "Opacity ${(glass.surfaceOpacity * 100).roundToInt()}% · Radius ${glass.cornerRadiusDp.roundToInt()}dp",
        icon = Icons.Rounded.AutoAwesome,
        initiallyExpanded = false
    ) {
        GlassSliderRow("Glass Transparency", "${(glass.glassTransparency * 100).roundToInt()}%", glass.glassTransparency, 0.35f..0.95f) { v ->
            onUpdateGlass { it.copy(glassTransparency = v) }
        }
        GlassSliderRow("Blur Intensity", "${(glass.blurIntensity * 100).roundToInt()}%", glass.blurIntensity, 0f..1f) { v ->
            onUpdateGlass { it.copy(blurIntensity = v) }
        }
        GlassSliderRow("Surface Opacity", "${(glass.surfaceOpacity * 100).roundToInt()}%", glass.surfaceOpacity, 0.35f..0.95f) { v ->
            onUpdateGlass { it.copy(surfaceOpacity = v) }
        }
        GlassSliderRow("Corner Radius", "${glass.cornerRadiusDp.roundToInt()} dp", glass.cornerRadiusDp, 12f..34f) { v ->
            onUpdateGlass { it.copy(cornerRadiusDp = v) }
        }
        GlassSliderRow("Background Dim", "${(glass.backgroundDim * 100).roundToInt()}%", glass.backgroundDim, 0f..0.75f) { v ->
            onUpdateGlass { it.copy(backgroundDim = v) }
        }
        GlassSliderRow("Border Intensity", "${(glass.borderIntensity * 100).roundToInt()}%", glass.borderIntensity, 0f..1f) { v ->
            onUpdateGlass { it.copy(borderIntensity = v) }
        }
        GlassSliderRow("Shadow Intensity", "${(glass.shadowIntensity * 100).roundToInt()}%", glass.shadowIntensity, 0f..1f) { v ->
            onUpdateGlass { it.copy(shadowIntensity = v) }
        }
    }

    ExpandableGlassSection(
        title = "Clock Typography",
        subtitle = glass.clockFontStyle.label,
        icon = Icons.Rounded.TextFields,
        initiallyExpanded = false
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ClockFontStyle.entries) { font ->
                GlassActionChip(
                    label = font.label,
                    selected = glass.clockFontStyle == font,
                    onClick = { onUpdateGlass { it.copy(clockFontStyle = font) } }
                )
            }
        }
    }
}

@Composable
private fun HomeSection(
    settings: HomeSettings,
    onUpdateHome: ((HomeSettings) -> HomeSettings) -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: () -> Unit
) {
    ExpandableGlassSection(
        title = "Grid, Icons & Dock",
        subtitle = "${settings.gridPreset.label} · ${settings.dockCount} dock icons · ${settings.pageCount} pages",
        icon = Icons.Rounded.GridView,
        initiallyExpanded = true
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GridPreset.entries) { preset ->
                GlassActionChip(
                    label = preset.label,
                    selected = settings.gridPreset == preset,
                    onClick = { onUpdateHome { it.copy(gridPreset = preset) } }
                )
            }
        }
        GlassSliderRow("Icon Size", "${settings.iconSizeDp.roundToInt()} dp", settings.iconSizeDp, 44f..68f) { v ->
            onUpdateHome { it.copy(iconSizeDp = v) }
        }
        GlassSliderRow("Dock Count", "${settings.dockCount}", settings.dockCount.toFloat(), 3f..5f) { v ->
            onUpdateHome { it.copy(dockCount = v.roundToInt()) }
        }
        GlassSwitchRow("Show App Labels", "Display titles beneath home icons", settings.showLabels) { checked ->
            onUpdateHome { it.copy(showLabels = checked) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GlassActionChip("Pages: ${settings.pageCount}", selected = true, onClick = {}, modifier = Modifier.weight(1f))
            GlassActionChip("Add", onClick = onAddPage, modifier = Modifier.weight(0.7f))
            GlassActionChip("Remove", onClick = onRemovePage, modifier = Modifier.weight(0.8f))
        }
    }

    ExpandableGlassSection(
        title = "Widgets & Notifications",
        subtitle = "Android AppWidgets & Glass Notification Center",
        icon = Icons.Rounded.Widgets,
        initiallyExpanded = false
    ) {
        GlassActionChip(
            label = "Add Android or Smart Widget",
            icon = Icons.Rounded.Widgets,
            onClick = onOpenWidgets,
            modifier = Modifier.fillMaxWidth()
        )
        GlassActionChip(
            label = "Open Notification Center",
            icon = Icons.Rounded.Notifications,
            onClick = onOpenNotificationCenter,
            modifier = Modifier.fillMaxWidth()
        )
    }

    ExpandableGlassSection(
        title = "Weather Preferences",
        subtitle = "${settings.weatherCity} · ${settings.weatherManualTempC}°C",
        icon = Icons.Rounded.WbSunny,
        initiallyExpanded = false
    ) {
        var cityDraft by remember(settings.weatherCity) { mutableStateOf(settings.weatherCity) }
        var condDraft by remember(settings.weatherManualCondition) { mutableStateOf(settings.weatherManualCondition) }
        OutlinedTextField(
            value = cityDraft,
            onValueChange = { cityDraft = it },
            label = { Text("City") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = condDraft,
            onValueChange = { condDraft = it },
            label = { Text("Manual Condition") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        GlassSliderRow("Manual Temp", "${settings.weatherManualTempC}°C", settings.weatherManualTempC.toFloat(), -20f..48f) { v ->
            onUpdateHome { it.copy(weatherManualTempC = v.roundToInt()) }
        }
        GlassSwitchRow(
            title = "Live Weather (Open-Meteo)",
            subtitle = "Optional no-key online weather. Falls back offline.",
            checked = settings.weatherUseOnline
        ) { checked ->
            onUpdateHome { it.copy(weatherUseOnline = checked) }
        }
        Button(
            onClick = {
                onUpdateHome { it.copy(weatherCity = cityDraft.trim(), weatherManualCondition = condDraft.trim()) }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Weather")
        }
    }
}

@Composable
private fun DrawerSection(
    settings: HomeSettings,
    onUpdateHome: ((HomeSettings) -> HomeSettings) -> Unit
) {
    val g = LocalNovaGlass.current
    GlassSurface(cornerRadius = g.innerCornerRadius) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Default Sorting", color = g.primaryText, style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(DrawerSortMode.entries) { mode ->
                    GlassActionChip(
                        label = mode.label,
                        selected = settings.drawerSortMode == mode,
                        onClick = { onUpdateHome { it.copy(drawerSortMode = mode) } }
                    )
                }
            }
            GlassSwitchRow("Show Search Bar", "Instant search at top of drawer", settings.drawerShowSearchBar) { checked ->
                onUpdateHome { it.copy(drawerShowSearchBar = checked) }
            }
            GlassSwitchRow("Show Categories", "Horizontally scrollable category chips", settings.drawerShowCategories) { checked ->
                onUpdateHome { it.copy(drawerShowCategories = checked) }
            }
        }
    }
}

@Composable
private fun GesturesAndAnimationsSection(
    settings: HomeSettings,
    onUpdateHome: ((HomeSettings) -> HomeSettings) -> Unit
) {
    ExpandableGlassSection(
        title = "Gesture Actions",
        subtitle = "Swipe, double tap, pinch & long press",
        icon = Icons.Rounded.Gesture,
        initiallyExpanded = true
    ) {
        GestureSelector("Swipe Up", settings.gestureSwipeUp) { a -> onUpdateHome { it.copy(gestureSwipeUp = a) } }
        GestureSelector("Swipe Down", settings.gestureSwipeDown) { a -> onUpdateHome { it.copy(gestureSwipeDown = a) } }
        GestureSelector("Double Tap", settings.gestureDoubleTap) { a -> onUpdateHome { it.copy(gestureDoubleTap = a) } }
        GestureSelector("Pinch In", settings.gesturePinch) { a -> onUpdateHome { it.copy(gesturePinch = a) } }
        GestureSelector("Long Press", settings.gestureLongPress) { a -> onUpdateHome { it.copy(gestureLongPress = a) } }
    }

    ExpandableGlassSection(
        title = "Motion & Speed",
        subtitle = "${settings.animationPreset.label} · ${"%.1f".format(settings.animationSpeed)}×",
        icon = Icons.Rounded.AutoAwesome,
        initiallyExpanded = false
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(AnimationPreset.entries) { preset ->
                GlassActionChip(
                    label = preset.label,
                    selected = settings.animationPreset == preset,
                    onClick = { onUpdateHome { it.copy(animationPreset = preset) } }
                )
            }
        }
        GlassSliderRow("Animation Speed", "${"%.1f".format(settings.animationSpeed)}×", settings.animationSpeed, 0.5f..1.8f) { v ->
            onUpdateHome { it.copy(animationSpeed = v) }
        }
    }
}

@Composable
private fun GestureSelector(label: String, selected: GestureAction, onSelect: (GestureAction) -> Unit) {
    val g = LocalNovaGlass.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = g.secondaryText)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GestureAction.entries) { action ->
                GlassActionChip(label = action.label, selected = action == selected, onClick = { onSelect(action) })
            }
        }
    }
}

@Composable
private fun BackupSection(
    exportedJson: String?,
    hasPrevious: Boolean,
    onExport: () -> Unit,
    onOpenImport: () -> Unit,
    onRestorePrevious: () -> Unit,
    onResetClick: () -> Unit,
    onCopyExport: (String) -> Unit
) {
    val g = LocalNovaGlass.current
    GlassSurface(cornerRadius = g.innerCornerRadius) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Backup, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp))
                Text("Local Backup & Restore", style = MaterialTheme.typography.titleMedium, color = g.primaryText)
            }
            Text(
                text = "All layouts and themes stay local on your device. No account or cloud required.",
                style = MaterialTheme.typography.labelSmall,
                color = g.secondaryText
            )
            Button(onClick = onExport, modifier = Modifier.fillMaxWidth().testTag("backup_export_button")) {
                Text("Export Configuration")
            }
            OutlinedButton(onClick = onOpenImport, modifier = Modifier.fillMaxWidth().testTag("backup_import_button")) {
                Text("Import Configuration JSON")
            }
            OutlinedButton(
                onClick = onRestorePrevious,
                enabled = hasPrevious,
                modifier = Modifier.fillMaxWidth().testTag("backup_restore_prev_button")
            ) {
                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Restore Previous Configuration")
            }
            TextButton(onClick = onResetClick, modifier = Modifier.fillMaxWidth().testTag("backup_reset_button")) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = g.danger, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Launcher Defaults", color = g.danger)
            }
            if (!exportedJson.isNullOrBlank()) {
                GlassSurface(cornerRadius = 12.dp) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Latest Snapshot", style = MaterialTheme.typography.labelLarge, color = g.accent)
                            TextButton(onClick = { onCopyExport(exportedJson) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                        Text(
                            text = exportedJson.take(300) + if (exportedJson.length > 300) "\n…" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = g.secondaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutSection(
    isDefaultLauncher: Boolean,
    installedCount: Int,
    onOpenDefaultLauncherPicker: () -> Unit
) {
    val g = LocalNovaGlass.current
    GlassSurface(cornerRadius = g.innerCornerRadius, accentGlow = true) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp))
                Text("NOVA UI", style = MaterialTheme.typography.titleLarge, color = g.primaryText)
            }
            Text("Powered by NOVANEX · Beyond the Ordinary.", style = MaterialTheme.typography.bodyMedium, color = g.accent)
            AboutMetaRow("Version", BuildConfig.VERSION_NAME)
            AboutMetaRow("Version Code", BuildConfig.VERSION_CODE.toString())
            AboutMetaRow("Package ID", BuildConfig.APPLICATION_ID)
            AboutMetaRow("Build UTC", BuildConfig.BUILD_TIME_UTC)
            AboutMetaRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            AboutMetaRow("Discovered Apps", "$installedCount")
            AboutMetaRow("Default Launcher", if (isDefaultLauncher) "Active" else "Not Set")
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onOpenDefaultLauncherPicker, modifier = Modifier.fillMaxWidth()) {
                Text(if (isDefaultLauncher) "Manage Default Home App" else "Set NOVA UI as Default Launcher")
            }
        }
    }
}

@Composable
private fun AboutMetaRow(label: String, value: String) {
    val g = LocalNovaGlass.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = g.secondaryText, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = g.primaryText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
