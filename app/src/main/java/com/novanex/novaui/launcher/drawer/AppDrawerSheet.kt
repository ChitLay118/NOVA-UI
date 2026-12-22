package com.novanex.novaui.launcher.drawer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.AppIconTile
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.AppCategory
import com.novanex.novaui.domain.models.DrawerSortMode
import com.novanex.novaui.domain.models.HomeFolder
import com.novanex.novaui.domain.models.HomeSettings
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.services.AppDiscoveryService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerSheet(
    apps: List<InstalledApp>,
    folders: List<HomeFolder>,
    homeSettings: HomeSettings,
    appDiscovery: AppDiscoveryService,
    onClose: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onPinToHome: (InstalledApp) -> Unit,
    onPinToDock: (InstalledApp) -> Unit,
    onAddToFolder: (String, InstalledApp) -> Unit,
    onToggleHidden: (InstalledApp, Boolean) -> Unit,
    onRenameApp: (InstalledApp, String?) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onUninstall: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val g = LocalNovaGlass.current
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(homeSettings.drawerSortMode) }
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }
    var showHiddenOnly by remember { mutableStateOf(false) }
    var menuApp by remember { mutableStateOf<InstalledApp?>(null) }
    var renameApp by remember { mutableStateOf<InstalledApp?>(null) }
    var folderPickApp by remember { mutableStateOf<InstalledApp?>(null) }

    val filteredApps = remember(apps, query, activeTab, selectedCategory, showHiddenOnly) {
        val base = if (showHiddenOnly) apps.filter { it.isHidden } else apps.filter { !it.isHidden }
        val qFiltered = if (query.isBlank()) base else {
            base.filter {
                it.displayLabel.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
        val catFiltered = if (!showHiddenOnly && selectedCategory != AppCategory.ALL) {
            qFiltered.filter { it.category == selectedCategory }
        } else {
            qFiltered
        }
        when (activeTab) {
            DrawerSortMode.ALPHABETICAL, DrawerSortMode.CATEGORY -> catFiltered.sortedBy { it.displayLabel.lowercase() }
            DrawerSortMode.RECENT -> catFiltered.sortedByDescending { it.installTimeMs }
            DrawerSortMode.FREQUENT -> catFiltered.sortedWith(
                compareByDescending<InstalledApp> { it.launchCount }.thenBy { it.displayLabel.lowercase() }
            )
        }
    }

    // Solid opaque-frosted backdrop eliminates ghosting / overlapping home screen elements
    val backdropColor = if (g.isDark) Color(0xF50B0E14) else Color(0xF5EFF3F9)

    Box(
        modifier = modifier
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
                    Text(
                        text = if (showHiddenOnly) "Hidden Apps" else "App Drawer",
                        style = MaterialTheme.typography.headlineMedium,
                        color = g.primaryText
                    )
                    Text(
                        text = "${filteredApps.size} apps",
                        style = MaterialTheme.typography.labelSmall,
                        color = g.secondaryText
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularGlassIconButton(
                        icon = if (showHiddenOnly) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = if (showHiddenOnly) "Show visible apps" else "View hidden apps",
                        tinted = showHiddenOnly,
                        onClick = { showHiddenOnly = !showHiddenOnly },
                        modifier = Modifier.testTag("drawer_hidden_toggle")
                    )
                    CircularGlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close app drawer",
                        onClick = onClose,
                        modifier = Modifier.testTag("drawer_close_button")
                    )
                }
            }

            if (homeSettings.drawerShowSearchBar) {
                Spacer(modifier = Modifier.height(10.dp))
                GlassSurface(
                    strong = true,
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                "Search apps...",
                                color = g.secondaryText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = g.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = g.secondaryText)
                                }
                            }
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = g.primaryText),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = g.primaryText,
                            unfocusedTextColor = g.primaryText,
                            cursorColor = g.accent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drawer_search_input")
                    )
                }
            }

            if (!showHiddenOnly) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(DrawerSortMode.entries) { mode ->
                        GlassActionChip(
                            label = mode.label,
                            selected = activeTab == mode,
                            onClick = { activeTab = mode }
                        )
                    }
                }

                if (homeSettings.drawerShowCategories) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AppCategory.entries) { cat ->
                            GlassActionChip(
                                label = cat.label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredApps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = g.secondaryText,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (showHiddenOnly) "No hidden applications" else "No matching applications",
                            style = MaterialTheme.typography.titleMedium,
                            color = g.primaryText
                        )
                    }
                }
            } else {
                val cols = homeSettings.gridPreset.cols
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize().testTag("drawer_apps_grid")
                ) {
                    items(filteredApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                        AppIconTile(
                            packageName = app.packageName,
                            activityName = app.activityName,
                            label = app.displayLabel,
                            appDiscovery = appDiscovery,
                            iconSize = homeSettings.iconSizeDp.dp,
                            showLabel = true,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { menuApp = app },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    menuApp?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { menuApp = null },
            containerColor = if (g.isDark) Color(0xFF161A23) else Color(0xFFF6F8FC)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = g.primaryText,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = g.secondaryText
                )
                Spacer(modifier = Modifier.height(14.dp))
                DrawerMenuAction(Icons.Rounded.PlayArrow, "Launch") { onLaunchApp(app); menuApp = null }
                DrawerMenuAction(Icons.AutoMirrored.Rounded.AddToHomeScreen, "Add to Home Screen") { onPinToHome(app); menuApp = null }
                DrawerMenuAction(Icons.Rounded.Dock, "Pin to Floating Dock") { onPinToDock(app); menuApp = null }
                if (folders.isNotEmpty()) {
                    DrawerMenuAction(Icons.Rounded.CreateNewFolder, "Add to Folder") {
                        folderPickApp = app
                        menuApp = null
                    }
                }
                DrawerMenuAction(Icons.Rounded.Edit, "Custom Label") { renameApp = app; menuApp = null }
                DrawerMenuAction(
                    if (app.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    if (app.isHidden) "Unhide Application" else "Hide Application"
                ) { onToggleHidden(app, !app.isHidden); menuApp = null }
                DrawerMenuAction(Icons.Rounded.Info, "Application Info") { onOpenAppInfo(app); menuApp = null }
                if (!app.isSystemApp) {
                    DrawerMenuAction(Icons.Rounded.DeleteOutline, "Uninstall", tint = g.danger) {
                        onUninstall(app); menuApp = null
                    }
                }
            }
        }
    }

    renameApp?.let { app ->
        var labelText by remember(app) { mutableStateOf(app.customLabel ?: app.label) }
        AlertDialog(
            onDismissRequest = { renameApp = null },
            title = { Text("Customize App Label") },
            text = {
                OutlinedTextField(
                    value = labelText,
                    onValueChange = { labelText = it },
                    label = { Text("Display label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onRenameApp(app, labelText); renameApp = null }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { onRenameApp(app, null); renameApp = null }) { Text("Reset Default") }
            }
        )
    }

    folderPickApp?.let { app ->
        AlertDialog(
            onDismissRequest = { folderPickApp = null },
            title = { Text("Add ${app.displayLabel} to Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    folders.forEach { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onAddToFolder(folder.id, app)
                                    folderPickApp = null
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = g.accent)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(folder.name, style = MaterialTheme.typography.titleMedium, color = g.primaryText)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { folderPickApp = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun DrawerMenuAction(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val g = LocalNovaGlass.current
    val resolvedTint = tint ?: g.primaryText
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = resolvedTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, color = resolvedTint, style = MaterialTheme.typography.bodyLarge)
    }
}
