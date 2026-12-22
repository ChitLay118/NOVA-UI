package com.novanex.novaui.data.repositories

import com.novanex.novaui.data.database.AppMetaEntity
import com.novanex.novaui.data.database.DockItemEntity
import com.novanex.novaui.data.database.FolderEntity
import com.novanex.novaui.data.database.FolderItemEntity
import com.novanex.novaui.data.database.NovaDao
import com.novanex.novaui.data.database.ShortcutEntity
import com.novanex.novaui.data.database.WidgetEntity
import com.novanex.novaui.data.datastore.SettingsDataStore
import com.novanex.novaui.domain.models.AnimationPreset
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ClockFontStyle
import com.novanex.novaui.domain.models.ControlTileSize
import com.novanex.novaui.domain.models.ControlTileType
import com.novanex.novaui.domain.models.DockEntry
import com.novanex.novaui.domain.models.DrawerSortMode
import com.novanex.novaui.domain.models.FolderAppRef
import com.novanex.novaui.domain.models.GestureAction
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.GridPreset
import com.novanex.novaui.domain.models.HomeFolder
import com.novanex.novaui.domain.models.HomeSettings
import com.novanex.novaui.domain.models.HomeShortcut
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.domain.models.PlacedWidget
import com.novanex.novaui.domain.models.SmartWidgetType
import com.novanex.novaui.domain.models.StatusBarConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LauncherRepository(
    private val dao: NovaDao,
    private val settingsDataStore: SettingsDataStore
) {
    val glassConfig: Flow<GlassConfig> = settingsDataStore.glassConfig
    val homeSettings: Flow<HomeSettings> = settingsDataStore.homeSettings
    val statusBarConfig: Flow<StatusBarConfig> = settingsDataStore.statusBarConfig
    val isInitialized: Flow<Boolean> = settingsDataStore.isInitialized
    val previousBackupJson: Flow<String?> = settingsDataStore.previousBackupJson
    val appMeta: Flow<List<AppMetaEntity>> = dao.observeAppMeta()

    val shortcuts: Flow<List<HomeShortcut>> = dao.observeShortcuts().map { list ->
        list.map {
            HomeShortcut(
                id = it.id,
                packageName = it.packageName,
                activityName = it.activityName,
                label = it.label,
                pageIndex = it.pageIndex,
                position = it.position
            )
        }
    }

    val folders: Flow<List<HomeFolder>> = combine(
        dao.observeFolders(),
        dao.observeFolderItems()
    ) { folders, items ->
        val grouped = items.groupBy { it.folderId }
        folders.map { f ->
            HomeFolder(
                id = f.id,
                name = f.name,
                pageIndex = f.pageIndex,
                position = f.position,
                items = (grouped[f.id] ?: emptyList()).map { item ->
                    FolderAppRef(item.packageName, item.activityName, item.label)
                }
            )
        }
    }

    val dockItems: Flow<List<DockEntry>> = dao.observeDockItems().map { list ->
        list.map { DockEntry(it.position, it.packageName, it.activityName, it.label) }
    }

    val widgets: Flow<List<PlacedWidget>> = dao.observeWidgets().map { list ->
        list.map { w ->
            PlacedWidget(
                id = w.id,
                pageIndex = w.pageIndex,
                orderIndex = w.orderIndex,
                isAndroidAppWidget = w.isAndroidAppWidget,
                smartType = w.smartTypeName?.let { name ->
                    runCatching { SmartWidgetType.valueOf(name) }.getOrNull()
                },
                appWidgetId = w.appWidgetId,
                providerPackage = w.providerPackage,
                providerClass = w.providerClass,
                label = w.label,
                colSpan = w.colSpan,
                rowSpan = w.rowSpan
            )
        }
    }

    suspend fun saveGlassConfig(config: GlassConfig) = settingsDataStore.saveGlassConfig(config)
    suspend fun saveHomeSettings(settings: HomeSettings) = settingsDataStore.saveHomeSettings(settings)
    suspend fun saveStatusBarConfig(config: StatusBarConfig) = settingsDataStore.saveStatusBarConfig(config)

    suspend fun seedInitialLayoutIfNeeded(discoveredApps: List<InstalledApp>) {
        val currentShortcuts = dao.getShortcutsSnapshot()
        val currentWidgets = dao.getWidgetsSnapshot()
        if (currentShortcuts.isNotEmpty() || currentWidgets.isNotEmpty()) {
            settingsDataStore.markInitialized()
            return
        }

        // Seed signature smart widgets on Page 0
        dao.upsertWidgets(
            listOf(
                WidgetEntity(
                    id = "widget_smart_clock",
                    pageIndex = 0,
                    orderIndex = 0,
                    isAndroidAppWidget = false,
                    smartTypeName = SmartWidgetType.CLOCK.name,
                    appWidgetId = -1,
                    providerPackage = null,
                    providerClass = null,
                    label = SmartWidgetType.CLOCK.label,
                    colSpan = 4,
                    rowSpan = 2
                ),
                WidgetEntity(
                    id = "widget_smart_weather",
                    pageIndex = 0,
                    orderIndex = 1,
                    isAndroidAppWidget = false,
                    smartTypeName = SmartWidgetType.WEATHER.name,
                    appWidgetId = -1,
                    providerPackage = null,
                    providerClass = null,
                    label = SmartWidgetType.WEATHER.label,
                    colSpan = 2,
                    rowSpan = 1
                ),
                WidgetEntity(
                    id = "widget_smart_battery",
                    pageIndex = 0,
                    orderIndex = 2,
                    isAndroidAppWidget = false,
                    smartTypeName = SmartWidgetType.BATTERY.name,
                    appWidgetId = -1,
                    providerPackage = null,
                    providerClass = null,
                    label = SmartWidgetType.BATTERY.label,
                    colSpan = 2,
                    rowSpan = 1
                ),
                WidgetEntity(
                    id = "widget_smart_calendar",
                    pageIndex = 1,
                    orderIndex = 0,
                    isAndroidAppWidget = false,
                    smartTypeName = SmartWidgetType.CALENDAR.name,
                    appWidgetId = -1,
                    providerPackage = null,
                    providerClass = null,
                    label = SmartWidgetType.CALENDAR.label,
                    colSpan = 4,
                    rowSpan = 1
                )
            )
        )

        // Seed real installed apps (never fake apps!) into dock and home screen
        val candidates = discoveredApps.filter { !it.isHidden }
        if (candidates.isNotEmpty()) {
            val dockPreferredKeywords = listOf("dialer", "phone", "messaging", "mms", "browser", "chrome", "camera", "contacts")
            val dockPicked = mutableListOf<InstalledApp>()
            for (kw in dockPreferredKeywords) {
                if (dockPicked.size >= 4) break
                val match = candidates.firstOrNull { app ->
                    app !in dockPicked && (
                        app.packageName.contains(kw, ignoreCase = true) ||
                            app.label.contains(kw, ignoreCase = true)
                        )
                }
                if (match != null) dockPicked.add(match)
            }
            for (app in candidates) {
                if (dockPicked.size >= 4) break
                if (app !in dockPicked) dockPicked.add(app)
            }

            dao.upsertDockItems(
                dockPicked.mapIndexed { idx, app ->
                    DockItemEntity(idx, app.packageName, app.activityName, app.label)
                }
            )

            val remaining = candidates.filter { it !in dockPicked }
            val page0Apps = remaining.take(8)
            val page1Apps = remaining.drop(8).take(8)

            val shortcutsToInsert = mutableListOf<ShortcutEntity>()
            page0Apps.forEachIndexed { idx, app ->
                shortcutsToInsert.add(
                    ShortcutEntity(
                        id = "sc_${app.packageName}_$idx",
                        packageName = app.packageName,
                        activityName = app.activityName,
                        label = app.label,
                        pageIndex = 0,
                        position = idx
                    )
                )
            }
            page1Apps.forEachIndexed { idx, app ->
                shortcutsToInsert.add(
                    ShortcutEntity(
                        id = "sc_${app.packageName}_p1_$idx",
                        packageName = app.packageName,
                        activityName = app.activityName,
                        label = app.label,
                        pageIndex = 1,
                        position = idx
                    )
                )
            }
            if (shortcutsToInsert.isNotEmpty()) {
                dao.upsertShortcuts(shortcutsToInsert)
            }

            // If we have enough real apps, create a starter "Essentials" folder on page 1
            val folderApps = remaining.drop(16).take(4)
            if (folderApps.size >= 2) {
                val folderId = "folder_essentials"
                dao.upsertFolder(FolderEntity(folderId, "Essentials", pageIndex = 1, position = page1Apps.size))
                dao.upsertFolderItems(
                    folderApps.mapIndexed { idx, app ->
                        FolderItemEntity(folderId, app.packageName, app.activityName, app.label, idx)
                    }
                )
            }
        }
        settingsDataStore.markInitialized()
    }

    suspend fun recordAppLaunch(packageName: String) {
        val current = dao.getAppMeta(packageName) ?: AppMetaEntity(packageName)
        dao.upsertAppMeta(
            current.copy(
                launchCount = current.launchCount + 1,
                lastLaunchMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        val current = dao.getAppMeta(packageName) ?: AppMetaEntity(packageName)
        dao.upsertAppMeta(current.copy(isHidden = hidden))
        if (hidden) {
            dao.deleteShortcutsForPackage(packageName)
            dao.deleteDockItemsForPackage(packageName)
            dao.deleteFolderItemsForPackage(packageName)
        }
    }

    suspend fun setCustomAppLabel(packageName: String, customLabel: String?) {
        val current = dao.getAppMeta(packageName) ?: AppMetaEntity(packageName)
        dao.upsertAppMeta(current.copy(customLabel = customLabel?.trim()?.takeIf { it.isNotEmpty() }))
    }

    suspend fun pinAppToHome(app: InstalledApp, pageIndex: Int) {
        val existing = dao.getShortcutsSnapshot().filter { it.pageIndex == pageIndex }
        val nextPos = (existing.maxOfOrNull { it.position } ?: -1) + 1
        dao.upsertShortcut(
            ShortcutEntity(
                id = "sc_${UUID.randomUUID().toString().take(8)}",
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.displayLabel,
                pageIndex = pageIndex,
                position = nextPos
            )
        )
    }

    suspend fun removeShortcut(id: String) = dao.deleteShortcut(id)

    suspend fun moveShortcut(shortcutId: String, targetPosition: Int, pageIndex: Int) {
        val pageShortcuts = dao.getShortcutsSnapshot()
            .filter { it.pageIndex == pageIndex }
            .sortedBy { it.position }
            .toMutableList()
        val index = pageShortcuts.indexOfFirst { it.id == shortcutId }
        if (index == -1) return
        val moved = pageShortcuts.removeAt(index)
        val clamped = targetPosition.coerceIn(0, pageShortcuts.size)
        pageShortcuts.add(clamped, moved)
        dao.upsertShortcuts(pageShortcuts.mapIndexed { idx, s -> s.copy(position = idx) })
    }

    suspend fun pinAppToDock(app: InstalledApp, position: Int? = null, maxDockCount: Int = 4) {
        val current = dao.getDockSnapshot().toMutableList()
        val targetPos = position ?: (0 until maxDockCount).firstOrNull { pos ->
            current.none { it.position == pos }
        } ?: (maxDockCount - 1)
        dao.upsertDockItem(
            DockItemEntity(
                position = targetPos.coerceIn(0, 4),
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.displayLabel
            )
        )
    }

    suspend fun removeDockItem(position: Int) = dao.deleteDockItem(position)

    suspend fun createFolder(name: String, pageIndex: Int, initialApps: List<InstalledApp> = emptyList()): String {
        val folderId = "fld_${UUID.randomUUID().toString().take(8)}"
        val existingPos = dao.getShortcutsSnapshot().filter { it.pageIndex == pageIndex }.maxOfOrNull { it.position } ?: 0
        dao.upsertFolder(FolderEntity(folderId, name.ifBlank { "Folder" }, pageIndex, existingPos + 1))
        if (initialApps.isNotEmpty()) {
            dao.upsertFolderItems(
                initialApps.mapIndexed { idx, app ->
                    FolderItemEntity(folderId, app.packageName, app.activityName, app.displayLabel, idx)
                }
            )
        }
        return folderId
    }

    suspend fun addAppToFolder(folderId: String, app: InstalledApp) {
        val count = dao.getFolderItemsSnapshot().count { it.folderId == folderId }
        dao.upsertFolderItem(
            FolderItemEntity(folderId, app.packageName, app.activityName, app.displayLabel, count)
        )
    }

    suspend fun removeAppFromFolder(folderId: String, packageName: String) {
        dao.removeItemFromFolder(folderId, packageName)
    }

    suspend fun renameFolder(folderId: String, name: String) {
        dao.renameFolder(folderId, name.ifBlank { "Folder" })
    }

    suspend fun deleteFolder(folderId: String) {
        dao.clearItemsForFolder(folderId)
        dao.deleteFolder(folderId)
    }

    suspend fun addSmartWidget(type: SmartWidgetType, pageIndex: Int) {
        val existing = dao.getWidgetsSnapshot().filter { it.pageIndex == pageIndex }
        val nextOrder = (existing.maxOfOrNull { it.orderIndex } ?: -1) + 1
        dao.upsertWidget(
            WidgetEntity(
                id = "wgt_${UUID.randomUUID().toString().take(8)}",
                pageIndex = pageIndex,
                orderIndex = nextOrder,
                isAndroidAppWidget = false,
                smartTypeName = type.name,
                appWidgetId = -1,
                providerPackage = null,
                providerClass = null,
                label = type.label,
                colSpan = type.defaultColSpan,
                rowSpan = type.defaultRowSpan
            )
        )
    }

    suspend fun addAndroidWidget(
        appWidgetId: Int,
        providerPackage: String,
        providerClass: String,
        label: String,
        pageIndex: Int,
        colSpan: Int,
        rowSpan: Int
    ) {
        val existing = dao.getWidgetsSnapshot().filter { it.pageIndex == pageIndex }
        val nextOrder = (existing.maxOfOrNull { it.orderIndex } ?: -1) + 1
        dao.upsertWidget(
            WidgetEntity(
                id = "appwgt_$appWidgetId",
                pageIndex = pageIndex,
                orderIndex = nextOrder,
                isAndroidAppWidget = true,
                smartTypeName = null,
                appWidgetId = appWidgetId,
                providerPackage = providerPackage,
                providerClass = providerClass,
                label = label,
                colSpan = colSpan.coerceIn(1, 4),
                rowSpan = rowSpan.coerceIn(1, 4)
            )
        )
    }

    suspend fun resizeWidget(widgetId: String, colSpan: Int, rowSpan: Int) {
        dao.resizeWidget(widgetId, colSpan.coerceIn(1, 4), rowSpan.coerceIn(1, 4))
    }

    suspend fun removeWidget(widgetId: String) = dao.deleteWidget(widgetId)

    suspend fun purgeMissingPackage(packageName: String) {
        dao.deleteShortcutsForPackage(packageName)
        dao.deleteDockItemsForPackage(packageName)
        dao.deleteFolderItemsForPackage(packageName)
    }

    suspend fun exportConfigurationJson(): String {
        val glass = settingsDataStore.getGlassConfigSnapshot()
        val home = settingsDataStore.getHomeSettingsSnapshot()
        val shortcuts = dao.getShortcutsSnapshot()
        val folders = dao.getFoldersSnapshot()
        val folderItems = dao.getFolderItemsSnapshot()
        val dock = dao.getDockSnapshot()
        val widgets = dao.getWidgetsSnapshot()

        val root = JSONObject().apply {
            put("format", "nova-ui-backup-v1")
            put("exportedAtUtc", System.currentTimeMillis())
            put("glass", JSONObject().apply {
                put("appearanceMode", glass.appearanceMode.name)
                put("glassTransparency", glass.glassTransparency.toDouble())
                put("blurIntensity", glass.blurIntensity.toDouble())
                put("surfaceOpacity", glass.surfaceOpacity.toDouble())
                put("cornerRadiusDp", glass.cornerRadiusDp.toDouble())
                put("accentColorHex", glass.accentColorHex)
                put("backgroundDim", glass.backgroundDim.toDouble())
                put("borderIntensity", glass.borderIntensity.toDouble())
                put("shadowIntensity", glass.shadowIntensity.toDouble())
                put("clockFontStyle", glass.clockFontStyle.name)
                put("wallpaperId", glass.wallpaperId)
            })
            put("home", JSONObject().apply {
                put("gridPreset", home.gridPreset.name)
                put("iconSizeDp", home.iconSizeDp.toDouble())
                put("showLabels", home.showLabels)
                put("dockCount", home.dockCount)
                put("pageCount", home.pageCount)
                put("weatherCity", home.weatherCity)
                put("weatherManualTempC", home.weatherManualTempC)
                put("weatherManualCondition", home.weatherManualCondition)
                put("weatherUseOnline", home.weatherUseOnline)
                put("animationPreset", home.animationPreset.name)
                put("animationSpeed", home.animationSpeed.toDouble())
                put("gestureSwipeUp", home.gestureSwipeUp.name)
                put("gestureSwipeDown", home.gestureSwipeDown.name)
                put("gestureDoubleTap", home.gestureDoubleTap.name)
                put("gesturePinch", home.gesturePinch.name)
                put("gestureLongPress", home.gestureLongPress.name)
                put("drawerSortMode", home.drawerSortMode.name)
                put("drawerShowCategories", home.drawerShowCategories)
                put("drawerShowSearchBar", home.drawerShowSearchBar)
            })
            val statusBar = settingsDataStore.getStatusBarConfigSnapshot()
            put("statusBar", JSONObject().apply {
                put("enabled", statusBar.enabled)
                put("showTime", statusBar.showTime)
                put("showDate", statusBar.showDate)
                put("showWifi", statusBar.showWifi)
                put("showMobileSignal", statusBar.showMobileSignal)
                put("showNetworkType", statusBar.showNetworkType)
                put("showBatteryPercent", statusBar.showBatteryPercent)
                put("showChargingIndicator", statusBar.showChargingIndicator)
                put("heightDp", statusBar.heightDp.toDouble())
                put("enableLeftSwipeNotification", statusBar.enableLeftSwipeNotification)
                put("enableRightSwipeControlCenter", statusBar.enableRightSwipeControlCenter)
                put("gestureSensitivity", statusBar.gestureSensitivity.toDouble())
                put("swipeDistanceDp", statusBar.swipeDistanceDp.toDouble())
                put("gestureAnimationSpeed", statusBar.gestureAnimationSpeed.toDouble())
                put("controlCenterGlassBackground", statusBar.controlCenterGlassBackground)
                put("controlCenterTileSize", statusBar.controlCenterTileSize.name)
                put("showBrightnessSlider", statusBar.showBrightnessSlider)
                put("showVolumeShortcut", statusBar.showVolumeShortcut)
                put("visibleControlTiles", JSONArray(statusBar.visibleControlTiles.toList()))
                put("tileOrder", JSONArray(statusBar.tileOrder))
            })
            put("shortcuts", JSONArray().apply {
                shortcuts.forEach {
                    put(JSONObject().apply {
                        put("id", it.id)
                        put("packageName", it.packageName)
                        put("activityName", it.activityName)
                        put("label", it.label)
                        put("pageIndex", it.pageIndex)
                        put("position", it.position)
                    })
                }
            })
            put("folders", JSONArray().apply {
                folders.forEach {
                    put(JSONObject().apply {
                        put("id", it.id)
                        put("name", it.name)
                        put("pageIndex", it.pageIndex)
                        put("position", it.position)
                    })
                }
            })
            put("folderItems", JSONArray().apply {
                folderItems.forEach {
                    put(JSONObject().apply {
                        put("folderId", it.folderId)
                        put("packageName", it.packageName)
                        put("activityName", it.activityName)
                        put("label", it.label)
                        put("sortOrder", it.sortOrder)
                    })
                }
            })
            put("dock", JSONArray().apply {
                dock.forEach {
                    put(JSONObject().apply {
                        put("position", it.position)
                        put("packageName", it.packageName)
                        put("activityName", it.activityName)
                        put("label", it.label)
                    })
                }
            })
            put("widgets", JSONArray().apply {
                widgets.filter { !it.isAndroidAppWidget }.forEach {
                    put(JSONObject().apply {
                        put("id", it.id)
                        put("pageIndex", it.pageIndex)
                        put("orderIndex", it.orderIndex)
                        put("smartTypeName", it.smartTypeName)
                        put("label", it.label)
                        put("colSpan", it.colSpan)
                        put("rowSpan", it.rowSpan)
                    })
                }
            })
        }
        val json = root.toString(2)
        settingsDataStore.savePreviousBackup(json)
        return json
    }

    suspend fun importConfigurationJson(rawJson: String): Result<Unit> = runCatching {
        val previous = exportConfigurationJson()
        val root = JSONObject(rawJson)
        require(root.optString("format") == "nova-ui-backup-v1") {
            "Unrecognized backup format."
        }
        root.optJSONObject("glass")?.let { g ->
            settingsDataStore.saveGlassConfig(
                GlassConfig(
                    appearanceMode = enumSafe(g.optString("appearanceMode"), AppearanceMode.DARK_AMOLED_GLASS),
                    glassTransparency = g.optDouble("glassTransparency", 0.72).toFloat().coerceIn(0.25f, 0.95f),
                    blurIntensity = g.optDouble("blurIntensity", 0.65).toFloat().coerceIn(0f, 1f),
                    surfaceOpacity = g.optDouble("surfaceOpacity", 0.62).toFloat().coerceIn(0.2f, 0.95f),
                    cornerRadiusDp = g.optDouble("cornerRadiusDp", 26.0).toFloat().coerceIn(12f, 36f),
                    accentColorHex = g.optLong("accentColorHex", 0xFF8B9FC4),
                    backgroundDim = g.optDouble("backgroundDim", 0.22).toFloat().coerceIn(0f, 0.75f),
                    borderIntensity = g.optDouble("borderIntensity", 0.55).toFloat().coerceIn(0f, 1f),
                    shadowIntensity = g.optDouble("shadowIntensity", 0.45).toFloat().coerceIn(0f, 1f),
                    clockFontStyle = enumSafe(g.optString("clockFontStyle"), ClockFontStyle.SPACE_GROTESK),
                    wallpaperId = g.optString("wallpaperId", "nova_obsidian_aurora")
                )
            )
        }
        root.optJSONObject("home")?.let { h ->
            settingsDataStore.saveHomeSettings(
                HomeSettings(
                    gridPreset = enumSafe(h.optString("gridPreset"), GridPreset.G4X5),
                    iconSizeDp = h.optDouble("iconSizeDp", 56.0).toFloat().coerceIn(44f, 68f),
                    showLabels = h.optBoolean("showLabels", true),
                    dockCount = h.optInt("dockCount", 4).coerceIn(3, 5),
                    pageCount = h.optInt("pageCount", 2).coerceIn(1, 6),
                    weatherCity = h.optString("weatherCity", "San Francisco"),
                    weatherManualTempC = h.optInt("weatherManualTempC", 21),
                    weatherManualCondition = h.optString("weatherManualCondition", "Clear Sky"),
                    weatherUseOnline = h.optBoolean("weatherUseOnline", false),
                    animationPreset = enumSafe(h.optString("animationPreset"), AnimationPreset.FLUID_SPRING),
                    animationSpeed = h.optDouble("animationSpeed", 1.0).toFloat().coerceIn(0.5f, 1.8f),
                    gestureSwipeUp = enumSafe(h.optString("gestureSwipeUp"), GestureAction.OPEN_DRAWER),
                    gestureSwipeDown = enumSafe(h.optString("gestureSwipeDown"), GestureAction.EXPAND_NOTIFICATIONS),
                    gestureDoubleTap = enumSafe(h.optString("gestureDoubleTap"), GestureAction.OPEN_CONTROL_PANEL),
                    gesturePinch = enumSafe(h.optString("gesturePinch"), GestureAction.OPEN_OVERVIEW),
                    gestureLongPress = enumSafe(h.optString("gestureLongPress"), GestureAction.OPEN_OVERVIEW),
                    drawerSortMode = enumSafe(h.optString("drawerSortMode"), DrawerSortMode.ALPHABETICAL),
                    drawerShowCategories = h.optBoolean("drawerShowCategories", true),
                    drawerShowSearchBar = h.optBoolean("drawerShowSearchBar", true)
                )
            )
        }
        root.optJSONObject("statusBar")?.let { s ->
            val visArr = s.optJSONArray("visibleControlTiles")
            val visSet = if (visArr == null) {
                ControlTileType.defaultIds
            } else {
                (0 until visArr.length()).mapNotNull { visArr.optString(it).takeIf { id -> id.isNotBlank() } }.toSet()
            }
            val ordArr = s.optJSONArray("tileOrder")
            val ordList = if (ordArr == null) {
                ControlTileType.defaultOrder
            } else {
                val parsed = (0 until ordArr.length()).mapNotNull { ordArr.optString(it).takeIf { id -> ControlTileType.fromId(id) != null } }.distinct()
                parsed + ControlTileType.defaultOrder.filter { it !in parsed }
            }
            settingsDataStore.saveStatusBarConfig(
                StatusBarConfig(
                    enabled = s.optBoolean("enabled", true),
                    showTime = s.optBoolean("showTime", true),
                    showDate = s.optBoolean("showDate", false),
                    showWifi = s.optBoolean("showWifi", true),
                    showMobileSignal = s.optBoolean("showMobileSignal", true),
                    showNetworkType = s.optBoolean("showNetworkType", true),
                    showBatteryPercent = s.optBoolean("showBatteryPercent", true),
                    showChargingIndicator = s.optBoolean("showChargingIndicator", true),
                    heightDp = s.optDouble("heightDp", 38.0).toFloat().coerceIn(28f, 52f),
                    enableLeftSwipeNotification = s.optBoolean("enableLeftSwipeNotification", true),
                    enableRightSwipeControlCenter = s.optBoolean("enableRightSwipeControlCenter", true),
                    gestureSensitivity = s.optDouble("gestureSensitivity", 1.0).toFloat().coerceIn(0.5f, 1.8f),
                    swipeDistanceDp = s.optDouble("swipeDistanceDp", 44.0).toFloat().coerceIn(24f, 96f),
                    gestureAnimationSpeed = s.optDouble("gestureAnimationSpeed", 1.0).toFloat().coerceIn(0.5f, 1.8f),
                    controlCenterGlassBackground = s.optBoolean("controlCenterGlassBackground", true),
                    controlCenterTileSize = enumSafe(s.optString("controlCenterTileSize"), ControlTileSize.MEDIUM),
                    showBrightnessSlider = s.optBoolean("showBrightnessSlider", true),
                    showVolumeShortcut = s.optBoolean("showVolumeShortcut", true),
                    visibleControlTiles = visSet,
                    tileOrder = ordList
                )
            )
        }
        root.optJSONArray("shortcuts")?.let { arr ->
            dao.clearShortcuts()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ShortcutEntity(
                    o.getString("id"),
                    o.getString("packageName"),
                    o.getString("activityName"),
                    o.getString("label"),
                    o.getInt("pageIndex"),
                    o.getInt("position")
                )
            }
            dao.upsertShortcuts(list)
        }
        root.optJSONArray("folders")?.let { arr ->
            dao.clearFolders()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                FolderEntity(o.getString("id"), o.getString("name"), o.getInt("pageIndex"), o.getInt("position"))
            }
            dao.upsertFolders(list)
        }
        root.optJSONArray("folderItems")?.let { arr ->
            dao.clearAllFolderItems()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                FolderItemEntity(
                    o.getString("folderId"),
                    o.getString("packageName"),
                    o.getString("activityName"),
                    o.getString("label"),
                    o.getInt("sortOrder")
                )
            }
            dao.upsertFolderItems(list)
        }
        root.optJSONArray("dock")?.let { arr ->
            dao.clearDock()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                DockItemEntity(
                    o.getInt("position"),
                    o.getString("packageName"),
                    o.getString("activityName"),
                    o.getString("label")
                )
            }
            dao.upsertDockItems(list)
        }
        root.optJSONArray("widgets")?.let { arr ->
            dao.clearWidgets()
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                WidgetEntity(
                    id = o.getString("id"),
                    pageIndex = o.getInt("pageIndex"),
                    orderIndex = o.getInt("orderIndex"),
                    isAndroidAppWidget = false,
                    smartTypeName = o.optString("smartTypeName").takeIf { it.isNotBlank() },
                    appWidgetId = -1,
                    providerPackage = null,
                    providerClass = null,
                    label = o.optString("label", "Widget"),
                    colSpan = o.optInt("colSpan", 4),
                    rowSpan = o.optInt("rowSpan", 1)
                )
            }
            dao.upsertWidgets(list)
        }
        settingsDataStore.savePreviousBackup(previous)
    }

    suspend fun resetLauncher(discoveredApps: List<InstalledApp>) {
        val snapshot = exportConfigurationJson()
        dao.clearShortcuts()
        dao.clearFolders()
        dao.clearAllFolderItems()
        dao.clearDock()
        dao.clearWidgets()
        dao.clearAppMeta()
        settingsDataStore.resetAllKeepingBackup(snapshot)
        seedInitialLayoutIfNeeded(discoveredApps)
    }

    private inline fun <reified T : Enum<T>> enumSafe(raw: String?, fallback: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
}
