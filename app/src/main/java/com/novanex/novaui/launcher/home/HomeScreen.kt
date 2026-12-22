package com.novanex.novaui.launcher.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novanex.novaui.core.design.AppIconTile
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.DockEntry
import com.novanex.novaui.domain.models.HomeFolder
import com.novanex.novaui.domain.models.HomeShortcut
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.domain.models.LauncherOverlay
import com.novanex.novaui.domain.models.PlacedWidget
import com.novanex.novaui.domain.models.SmartWidgetType
import com.novanex.novaui.launcher.LauncherUiState
import com.novanex.novaui.services.AppDiscoveryService
import com.novanex.novaui.statusbar.NovaCustomStatusBar
import com.novanex.novaui.statusbar.NovaStatusBarState
import com.novanex.novaui.widgets.PlacedWidgetCard
import com.novanex.novaui.widgets.androidwidgets.NovaAppWidgetManager

@Composable
fun HomeScreen(
    state: LauncherUiState,
    statusBarState: NovaStatusBarState,
    notificationCount: Int,
    showNotificationBadge: Boolean,
    appDiscovery: AppDiscoveryService,
    widgetManager: NovaAppWidgetManager,
    onPageChanged: (Int) -> Unit,
    onLaunchApp: (String, String) -> Unit,
    onOpenOverlay: (LauncherOverlay) -> Unit,
    onExecuteSwipeUp: () -> Unit,
    onExecuteSwipeDown: () -> Unit,
    onExecuteDoubleTap: () -> Unit,
    onExecutePinch: () -> Unit,
    onExecuteLongPress: () -> Unit,
    onSetEditMode: (Boolean) -> Unit,
    onRemoveShortcut: (String) -> Unit,
    onMoveShortcut: (String, Int, Int) -> Unit,
    onRemoveDockItem: (Int) -> Unit,
    onCreateFolder: (String) -> Unit,
    onResizeWidget: (String, Int, Int) -> Unit,
    onRemoveWidget: (PlacedWidget) -> Unit,
    onOpenDefaultLauncherPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val pageCount = state.homeSettings.pageCount.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = state.activePage.coerceIn(0, pageCount - 1)) { pageCount }

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    LaunchedEffect(state.activePage, pageCount) {
        val target = state.activePage.coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    var dragAccum by remember { mutableFloatStateOf(0f) }
    var showNewFolderDialog by remember { mutableStateOf(false) }

    val appLabelMap = remember(state.installedApps) {
        state.installedApps.associateBy { it.packageName }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(state.homeSettings.gestureDoubleTap, state.homeSettings.gestureLongPress) {
                detectTapGestures(
                    onDoubleTap = { onExecuteDoubleTap() },
                    onLongPress = { onExecuteLongPress() }
                )
            }
            .pointerInput(state.homeSettings.gestureSwipeUp, state.homeSettings.gestureSwipeDown) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onDragEnd = {
                        if (dragAccum < -90f) {
                            onExecuteSwipeUp()
                        } else if (dragAccum > 90f) {
                            onExecuteSwipeDown()
                        }
                        dragAccum = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                    }
                )
            }
            .pointerInput(state.homeSettings.gesturePinch) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom < 0.82f) {
                        onExecutePinch()
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (state.statusBarConfig.enabled) Modifier else Modifier.windowInsetsPadding(WindowInsets.statusBars)
                )
        ) {
            if (state.statusBarConfig.enabled) {
                NovaCustomStatusBar(
                    status = statusBarState,
                    config = state.statusBarConfig,
                    onLeftSwipeDown = { onOpenOverlay(LauncherOverlay.NotificationCenter) },
                    onRightSwipeDown = { onOpenOverlay(LauncherOverlay.ControlPanel) }
                )
            }

            // Minimal refined top header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.editMode) {
                    Surface(
                        color = g.accent,
                        shape = RoundedCornerShape(50),
                        onClick = { onSetEditMode(false) },
                        modifier = Modifier.height(48.dp).testTag("home_edit_done_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Done editing", tint = g.onAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Done", color = g.onAccent, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else if (!state.isDefaultLauncher) {
                    GlassActionChip(
                        label = "Set Default",
                        icon = Icons.Rounded.Home,
                        onClick = onOpenDefaultLauncherPicker,
                        modifier = Modifier.testTag("set_default_launcher_chip")
                    )
                } else {
                    Text(
                        text = "NOVA UI",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.0.sp),
                        color = g.primaryText.copy(alpha = 0.72f),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CircularGlassIconButton(
                        icon = Icons.Rounded.Notifications,
                        contentDescription = "Open NOVA Glass Notification Center",
                        badgeCount = if (showNotificationBadge) notificationCount else 0,
                        onClick = { onOpenOverlay(LauncherOverlay.NotificationCenter) },
                        modifier = Modifier.testTag("home_notification_center_button")
                    )
                    CircularGlassIconButton(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Open smart glass control panel",
                        onClick = { onOpenOverlay(LauncherOverlay.ControlPanel) },
                        modifier = Modifier.testTag("home_control_panel_button")
                    )
                    CircularGlassIconButton(
                        icon = Icons.Rounded.Palette,
                        contentDescription = "Open customization center",
                        onClick = { onOpenOverlay(LauncherOverlay.Customization) },
                        modifier = Modifier.testTag("home_customization_button")
                    )
                }
            }

            // Edit Mode quick toolbar
            AnimatedVisibility(visible = state.editMode, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionChip(
                        label = "Widget",
                        icon = Icons.Rounded.Widgets,
                        onClick = { onOpenOverlay(LauncherOverlay.WidgetPicker) },
                        modifier = Modifier.weight(1f).testTag("edit_add_widget_chip")
                    )
                    GlassActionChip(
                        label = "Folder",
                        icon = Icons.Rounded.CreateNewFolder,
                        onClick = { showNewFolderDialog = true },
                        modifier = Modifier.weight(1f).testTag("edit_new_folder_chip")
                    )
                    GlassActionChip(
                        label = "Wall",
                        icon = Icons.Rounded.Wallpaper,
                        onClick = { onOpenOverlay(LauncherOverlay.WallpaperPicker) },
                        modifier = Modifier.weight(1f).testTag("edit_wallpaper_chip")
                    )
                }
            }

            // Multi-page home canvas
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val pageWidgets = state.widgets
                    .filter { it.pageIndex == page }
                    .sortedBy { it.orderIndex }
                val pageShortcuts = state.shortcuts
                    .filter { it.pageIndex == page }
                    .sortedBy { it.position }
                val pageFolders = state.folders
                    .filter { it.pageIndex == page }
                    .sortedBy { it.position }

                val cols = state.homeSettings.gridPreset.cols
                val iconSize = state.homeSettings.iconSizeDp.dp
                val showLabels = state.homeSettings.showLabels

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val pairedWeatherBattery = pageWidgets.filter {
                        it.smartType == SmartWidgetType.WEATHER || it.smartType == SmartWidgetType.BATTERY
                    }
                    val otherWidgets = pageWidgets.filterNot {
                        it.smartType == SmartWidgetType.WEATHER || it.smartType == SmartWidgetType.BATTERY
                    }

                    items(otherWidgets.size, key = { "w_${otherWidgets[it].id}" }) { idx ->
                        val w = otherWidgets[idx]
                        PlacedWidgetCard(
                            widget = w,
                            battery = state.battery,
                            weather = state.weather,
                            editMode = state.editMode,
                            widgetManager = widgetManager,
                            onWeatherClick = { onOpenOverlay(LauncherOverlay.Customization) },
                            onBatteryClick = { onOpenOverlay(LauncherOverlay.ControlPanel) },
                            onResize = { c, r -> onResizeWidget(w.id, c, r) },
                            onRemove = { onRemoveWidget(w) }
                        )
                    }

                    if (pairedWeatherBattery.isNotEmpty()) {
                        item(key = "paired_wb_$page") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pairedWeatherBattery.forEach { w ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        PlacedWidgetCard(
                                            widget = w,
                                            battery = state.battery,
                                            weather = state.weather,
                                            editMode = state.editMode,
                                            widgetManager = widgetManager,
                                            onWeatherClick = { onOpenOverlay(LauncherOverlay.Customization) },
                                            onBatteryClick = { onOpenOverlay(LauncherOverlay.ControlPanel) },
                                            onResize = { c, r -> onResizeWidget(w.id, c, r) },
                                            onRemove = { onRemoveWidget(w) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val combinedCount = pageShortcuts.size + pageFolders.size
                    if (combinedCount == 0 && pageWidgets.isEmpty()) {
                        item(key = "empty_$page") {
                            GlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                cornerRadius = g.cornerRadius
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = g.accent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Page ${page + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = g.primaryText
                                    )
                                    Text(
                                        text = "Swipe up for apps or long press to customize.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = g.secondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        val cells = buildList {
                            pageShortcuts.forEach { add(HomeGridCell.Shortcut(it)) }
                            pageFolders.forEach { add(HomeGridCell.Folder(it)) }
                        }
                        val rows = cells.chunked(cols)
                        item(key = "grid_spacer_$page") { Spacer(modifier = Modifier.height(4.dp)) }
                        items(rows.size, key = { "row_${page}_$it" }) { rowIdx ->
                            val rowCells = rows[rowIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowCells.forEach { cell ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        when (cell) {
                                            is HomeGridCell.Shortcut -> {
                                                val s = cell.shortcut
                                                val resolvedLabel = appLabelMap[s.packageName]?.displayLabel ?: s.label
                                                HomeShortcutCell(
                                                    shortcut = s,
                                                    label = resolvedLabel,
                                                    iconSize = iconSize,
                                                    showLabel = showLabels,
                                                    editMode = state.editMode,
                                                    appDiscovery = appDiscovery,
                                                    onClick = {
                                                        if (!state.editMode) {
                                                            onLaunchApp(s.packageName, s.activityName)
                                                        }
                                                    },
                                                    onLongClick = { onSetEditMode(true) },
                                                    onMoveLeft = { onMoveShortcut(s.id, (s.position - 1).coerceAtLeast(0), page) },
                                                    onMoveRight = { onMoveShortcut(s.id, s.position + 1, page) },
                                                    onRemove = { onRemoveShortcut(s.id) }
                                                )
                                            }
                                            is HomeGridCell.Folder -> {
                                                FolderPreviewTile(
                                                    folder = cell.folder,
                                                    iconSize = iconSize,
                                                    showLabel = showLabels,
                                                    appDiscovery = appDiscovery,
                                                    onClick = { onOpenOverlay(LauncherOverlay.FolderDialog(cell.folder.id)) },
                                                    onLongClick = { onSetEditMode(true) }
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(cols - rowCells.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item(key = "bottom_pad_$page") { Spacer(modifier = Modifier.height(10.dp)) }
                }
            }

            // Minimal Page Indicator Capsules
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { idx ->
                    val selected = idx == pagerState.currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 20.dp else 6.dp,
                        animationSpec = spring(),
                        label = "page_dot_w"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (selected) g.accent else g.primaryText.copy(alpha = 0.26f))
                            .clickable { onPageChanged(idx) }
                    )
                }
            }

            // Sleek Floating NOVANEX Glass Dock
            FloatingGlassDock(
                dockItems = state.dockItems.take(state.homeSettings.dockCount),
                appMap = appLabelMap,
                editMode = state.editMode,
                appDiscovery = appDiscovery,
                onLaunchApp = onLaunchApp,
                onRemoveDockItem = onRemoveDockItem,
                onOpenDrawer = { onOpenOverlay(LauncherOverlay.AppDrawer(focusSearch = false)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 14.dp)
                    .navigationBarsPadding()
            )
        }
    }

    if (showNewFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("Create App Folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_folder_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateFolder(folderName.trim().ifBlank { "New Folder" })
                        showNewFolderDialog = false
                    },
                    modifier = Modifier.testTag("confirm_create_folder_button")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private sealed interface HomeGridCell {
    data class Shortcut(val shortcut: HomeShortcut) : HomeGridCell
    data class Folder(val folder: HomeFolder) : HomeGridCell
}

@Composable
private fun HomeShortcutCell(
    shortcut: HomeShortcut,
    label: String,
    iconSize: Dp,
    showLabel: Boolean,
    editMode: Boolean,
    appDiscovery: AppDiscoveryService,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onRemove: () -> Unit
) {
    val g = LocalNovaGlass.current
    Box(modifier = Modifier.fillMaxWidth()) {
        AppIconTile(
            packageName = shortcut.packageName,
            activityName = shortcut.activityName,
            label = label,
            appDiscovery = appDiscovery,
            iconSize = iconSize,
            showLabel = showLabel,
            onClick = onClick,
            onLongClick = onLongClick,
            modifier = Modifier.fillMaxWidth().testTag("home_shortcut_${shortcut.packageName}")
        )
        if (editMode) {
            Row(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    onClick = onMoveLeft,
                    shape = CircleShape,
                    color = g.glassFillStrong,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Move left",
                            tint = g.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    onClick = onRemove,
                    shape = CircleShape,
                    color = g.danger,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Remove shortcut",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Surface(
                    onClick = onMoveRight,
                    shape = CircleShape,
                    color = g.glassFillStrong,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Move right",
                            tint = g.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderPreviewTile(
    folder: HomeFolder,
    iconSize: Dp,
    showLabel: Boolean,
    appDiscovery: AppDiscoveryService,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val shape = RoundedCornerShape((iconSize * 0.27f).coerceIn(10.dp, 18.dp))
    val previewApps = folder.items.take(4)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("folder_tile_${folder.id}")
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(shape)
                .background(g.glassFillStrong)
                .border(0.75.dp, g.glassBorder, shape)
                .padding(6.dp)
        ) {
            if (previewApps.isEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.CreateNewFolder,
                    contentDescription = folder.name,
                    tint = g.accent,
                    modifier = Modifier.size(22.dp).align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val chunks = previewApps.chunked(2)
                    chunks.forEach { row ->
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            row.forEach { ref ->
                                var icon by remember(ref.packageName) {
                                    mutableStateOf(appDiscovery.getCachedIcon(ref.packageName, ref.activityName))
                                }
                                LaunchedEffect(ref.packageName) {
                                    if (icon == null) {
                                        icon = appDiscovery.loadAppIcon(ref.packageName, ref.activityName)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(g.glassFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val loaded = icon
                                    if (loaded != null) {
                                        Image(
                                            bitmap = loaded,
                                            contentDescription = ref.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = ref.label.take(1).uppercase(),
                                            color = g.primaryText,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (row.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.name,
                color = g.primaryText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FloatingGlassDock(
    dockItems: List<DockEntry>,
    appMap: Map<String, InstalledApp>,
    editMode: Boolean,
    appDiscovery: AppDiscoveryService,
    onLaunchApp: (String, String) -> Unit,
    onRemoveDockItem: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    GlassSurface(
        strong = true,
        cornerRadius = (g.cornerRadius + 4.dp).coerceAtMost(34.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            dockItems.forEach { entry ->
                val resolved = appMap[entry.packageName]?.displayLabel ?: entry.label
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    AppIconTile(
                        packageName = entry.packageName,
                        activityName = entry.activityName,
                        label = resolved,
                        appDiscovery = appDiscovery,
                        iconSize = 50.dp,
                        showLabel = false,
                        onClick = {
                            if (!editMode) onLaunchApp(entry.packageName, entry.activityName)
                        },
                        onLongClick = { if (editMode) onRemoveDockItem(entry.position) },
                        modifier = Modifier.testTag("dock_app_${entry.position}")
                    )
                    if (editMode) {
                        Surface(
                            onClick = { onRemoveDockItem(entry.position) },
                            shape = CircleShape,
                            color = g.danger,
                            modifier = Modifier.size(22.dp).align(Alignment.TopEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "Unpin", tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(g.accent.copy(alpha = 0.20f))
                    .border(0.75.dp, g.accent.copy(alpha = 0.45f), RoundedCornerShape(15.dp))
                    .clickable(onClick = onOpenDrawer)
                    .testTag("dock_drawer_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = "Open app drawer",
                    tint = g.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
