package com.novanex.novaui.launcher

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.novanex.novaui.core.utilities.WallpaperHelper
import com.novanex.novaui.data.repositories.LauncherRepository
import com.novanex.novaui.domain.models.BatterySnapshot
import com.novanex.novaui.domain.models.DockEntry
import com.novanex.novaui.domain.models.GestureAction
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.HomeFolder
import com.novanex.novaui.domain.models.HomeSettings
import com.novanex.novaui.domain.models.HomeShortcut
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.domain.models.LauncherOverlay
import com.novanex.novaui.domain.models.NovaWallpapers
import com.novanex.novaui.domain.models.PlacedWidget
import com.novanex.novaui.domain.models.SmartWidgetType
import com.novanex.novaui.domain.models.StatusBarConfig
import com.novanex.novaui.domain.models.WeatherSnapshot
import com.novanex.novaui.services.AppDiscoveryService
import com.novanex.novaui.services.DeviceTelemetryService
import com.novanex.novaui.widgets.androidwidgets.AvailableWidgetProvider
import com.novanex.novaui.widgets.androidwidgets.NovaAppWidgetManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isLoading: Boolean = true,
    val isDefaultLauncher: Boolean = false,
    val glassConfig: GlassConfig = GlassConfig(),
    val homeSettings: HomeSettings = HomeSettings(),
    val statusBarConfig: StatusBarConfig = StatusBarConfig(),
    val installedApps: List<InstalledApp> = emptyList(),
    val shortcuts: List<HomeShortcut> = emptyList(),
    val folders: List<HomeFolder> = emptyList(),
    val dockItems: List<DockEntry> = emptyList(),
    val widgets: List<PlacedWidget> = emptyList(),
    val overlay: LauncherOverlay = LauncherOverlay.None,
    val editMode: Boolean = false,
    val activePage: Int = 0,
    val battery: BatterySnapshot = BatterySnapshot(),
    val weather: WeatherSnapshot = WeatherSnapshot("San Francisco", 21, "Clear Sky", isLive = false),
    val customWallpaperBitmap: ImageBitmap? = null,
    val availableWidgetProviders: List<AvailableWidgetProvider> = emptyList(),
    val statusMessage: String? = null,
    val lastExportedJson: String? = null,
    val hasPreviousBackup: Boolean = false
)

class LauncherViewModel(
    private val appContext: Context,
    private val repository: LauncherRepository,
    val appDiscovery: AppDiscoveryService,
    val telemetry: DeviceTelemetryService,
    val widgetManager: NovaAppWidgetManager
) : ViewModel() {

    private val _rawInstalledApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _overlay = MutableStateFlow<LauncherOverlay>(LauncherOverlay.None)
    private val _editMode = MutableStateFlow(false)
    private val _activePage = MutableStateFlow(0)
    private val _battery = MutableStateFlow(telemetry.readBatterySnapshot())
    private val _weather = MutableStateFlow(WeatherSnapshot("San Francisco", 21, "Clear Sky", isLive = false))
    private val _customWallpaper = MutableStateFlow<ImageBitmap?>(null)
    private val _providers = MutableStateFlow<List<AvailableWidgetProvider>>(emptyList())
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _lastExportedJson = MutableStateFlow<String?>(null)
    private val _isDefaultLauncher = MutableStateFlow(appDiscovery.isDefaultLauncher())
    private val _isLoading = MutableStateFlow(true)

    val overlay: StateFlow<LauncherOverlay> = _overlay.asStateFlow()
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        listOf(
            repository.glassConfig,
            repository.homeSettings,
            _rawInstalledApps,
            repository.appMeta,
            repository.shortcuts,
            repository.folders,
            repository.dockItems,
            repository.widgets,
            _overlay,
            _editMode,
            _activePage,
            _battery,
            _weather,
            _customWallpaper,
            _providers,
            _statusMessage,
            _lastExportedJson,
            repository.previousBackupJson,
            _isDefaultLauncher,
            _isLoading,
            repository.statusBarConfig
        )
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val glass = arr[0] as GlassConfig
        @Suppress("UNCHECKED_CAST")
        val settings = arr[1] as HomeSettings
        @Suppress("UNCHECKED_CAST")
        val rawApps = arr[2] as List<InstalledApp>
        @Suppress("UNCHECKED_CAST")
        val metaList = arr[3] as List<com.novanex.novaui.data.database.AppMetaEntity>
        val metaMap = metaList.associateBy { it.packageName }
        val mergedApps = rawApps.map { app ->
            val m = metaMap[app.packageName]
            if (m != null) {
                app.copy(
                    isHidden = m.isHidden,
                    launchCount = m.launchCount,
                    lastLaunchMs = m.lastLaunchMs,
                    customLabel = m.customLabel
                )
            } else {
                app
            }
        }
        @Suppress("UNCHECKED_CAST")
        val shortcuts = arr[4] as List<HomeShortcut>
        @Suppress("UNCHECKED_CAST")
        val folders = arr[5] as List<HomeFolder>
        @Suppress("UNCHECKED_CAST")
        val dock = arr[6] as List<DockEntry>
        @Suppress("UNCHECKED_CAST")
        val widgets = arr[7] as List<PlacedWidget>
        val overlay = arr[8] as LauncherOverlay
        val editMode = arr[9] as Boolean
        val activePage = (arr[10] as Int).coerceIn(0, (settings.pageCount - 1).coerceAtLeast(0))
        val battery = arr[11] as BatterySnapshot
        val weather = arr[12] as WeatherSnapshot
        val customBmp = arr[13] as ImageBitmap?
        @Suppress("UNCHECKED_CAST")
        val providers = arr[14] as List<AvailableWidgetProvider>
        val statusMsg = arr[15] as String?
        val exported = arr[16] as String?
        val prevBackup = arr[17] as String?
        val isDefault = arr[18] as Boolean
        val loading = arr[19] as Boolean
        val statusBar = arr[20] as StatusBarConfig

        LauncherUiState(
            isLoading = loading,
            isDefaultLauncher = isDefault,
            glassConfig = glass,
            homeSettings = settings,
            statusBarConfig = statusBar,
            installedApps = mergedApps,
            shortcuts = shortcuts,
            folders = folders,
            dockItems = dock,
            widgets = widgets,
            overlay = overlay,
            editMode = editMode,
            activePage = activePage,
            battery = battery,
            weather = weather,
            customWallpaperBitmap = customBmp,
            availableWidgetProviders = providers,
            statusMessage = statusMsg,
            lastExportedJson = exported,
            hasPreviousBackup = !prevBackup.isNullOrBlank()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    init {
        refreshAll(initialSeed = true)
    }

    fun refreshAll(initialSeed: Boolean = false) {
        viewModelScope.launch {
            runCatching {
                _isDefaultLauncher.value = appDiscovery.isDefaultLauncher()
                _battery.value = telemetry.readBatterySnapshot()
                val apps = appDiscovery.discoverLaunchableApps()
                _rawInstalledApps.value = apps
                if (initialSeed) {
                    repository.seedInitialLayoutIfNeeded(apps)
                }
                _providers.value = widgetManager.getInstalledProviders()

                val currentGlass = uiState.value.glassConfig
                if (!currentGlass.customWallpaperUri.isNullOrBlank()) {
                    _customWallpaper.value = WallpaperHelper.loadCustomWallpaperBitmap(currentGlass.customWallpaperUri)
                }
                refreshWeather()
            }
            _isLoading.value = false
        }
    }

    fun onResumeRefresh() {
        runCatching {
            _isDefaultLauncher.value = appDiscovery.isDefaultLauncher()
            _battery.value = telemetry.readBatterySnapshot()
        }
        viewModelScope.launch {
            runCatching {
                val apps = appDiscovery.discoverLaunchableApps()
                _rawInstalledApps.value = apps
                val uri = uiState.value.glassConfig.customWallpaperUri
                if (uri != null && _customWallpaper.value == null) {
                    _customWallpaper.value = WallpaperHelper.loadCustomWallpaperBitmap(uri)
                }
            }
        }
    }

    fun onPackageChanged(packageName: String) {
        appDiscovery.invalidateIconCacheForPackage(packageName)
        viewModelScope.launch {
            val apps = appDiscovery.discoverLaunchableApps()
            _rawInstalledApps.value = apps
            val stillInstalled = apps.any { it.packageName == packageName }
            if (!stillInstalled) {
                repository.purgeMissingPackage(packageName)
            }
            _providers.value = widgetManager.getInstalledProviders()
        }
    }

    fun refreshBattery() {
        _battery.value = telemetry.readBatterySnapshot()
    }

    fun refreshWeather() {
        val s = uiState.value.homeSettings
        viewModelScope.launch {
            _weather.value = if (s.weatherUseOnline) {
                telemetry.fetchOptionalWeather(
                    city = s.weatherCity,
                    fallbackTempC = s.weatherManualTempC,
                    fallbackCondition = s.weatherManualCondition
                )
            } else {
                WeatherSnapshot(
                    city = s.weatherCity.ifBlank { "Local" },
                    tempC = s.weatherManualTempC,
                    condition = s.weatherManualCondition.ifBlank { "Clear Sky" },
                    isLive = false
                )
            }
        }
    }

    fun launchApp(packageName: String, activityName: String) {
        val launched = appDiscovery.launchApp(packageName, activityName)
        if (launched) {
            viewModelScope.launch { repository.recordAppLaunch(packageName) }
        } else {
            showMessage("Unable to launch app (may be disabled or removed).")
        }
    }

    fun setOverlay(overlay: LauncherOverlay) {
        _overlay.value = overlay
        if (overlay == LauncherOverlay.WidgetPicker) {
            _providers.value = widgetManager.getInstalledProviders()
        }
    }

    fun closeOverlay() {
        _overlay.value = LauncherOverlay.None
    }

    fun setEditMode(enabled: Boolean) {
        _editMode.value = enabled
    }

    fun setActivePage(page: Int) {
        val max = (uiState.value.homeSettings.pageCount - 1).coerceAtLeast(0)
        _activePage.value = page.coerceIn(0, max)
    }

    fun executeGesture(action: GestureAction) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_DRAWER -> setOverlay(LauncherOverlay.AppDrawer(focusSearch = false))
            GestureAction.OPEN_SEARCH -> setOverlay(LauncherOverlay.AppDrawer(focusSearch = true))
            GestureAction.EXPAND_NOTIFICATIONS -> telemetry.expandNotificationShade()
            GestureAction.OPEN_CONTROL_PANEL -> {
                refreshBattery()
                setOverlay(LauncherOverlay.ControlPanel)
            }
            GestureAction.OPEN_CUSTOMIZATION -> setOverlay(LauncherOverlay.Customization)
            GestureAction.OPEN_OVERVIEW -> setOverlay(LauncherOverlay.Overview)
            GestureAction.OPEN_WALLPAPERS -> setOverlay(LauncherOverlay.WallpaperPicker)
            GestureAction.OPEN_NOTIFICATION_CENTER -> setOverlay(LauncherOverlay.NotificationCenter)
        }
    }

    fun updateGlassConfig(transform: (GlassConfig) -> GlassConfig) {
        viewModelScope.launch {
            val next = transform(uiState.value.glassConfig)
            repository.saveGlassConfig(next)
        }
    }

    fun updateHomeSettings(transform: (HomeSettings) -> HomeSettings) {
        viewModelScope.launch {
            val next = transform(uiState.value.homeSettings)
            repository.saveHomeSettings(next)
            if (next.weatherCity != uiState.value.homeSettings.weatherCity ||
                next.weatherManualTempC != uiState.value.homeSettings.weatherManualTempC ||
                next.weatherManualCondition != uiState.value.homeSettings.weatherManualCondition ||
                next.weatherUseOnline != uiState.value.homeSettings.weatherUseOnline
            ) {
                refreshWeather()
            }
        }
    }

    fun updateStatusBarConfig(transform: (StatusBarConfig) -> StatusBarConfig) {
        viewModelScope.launch {
            val next = transform(uiState.value.statusBarConfig)
            repository.saveStatusBarConfig(next)
        }
    }

    fun selectBuiltInWallpaper(wallpaperId: String, applyToSystem: Boolean = false) {
        viewModelScope.launch {
            val wp = NovaWallpapers.byId(wallpaperId)
            _customWallpaper.value = null
            repository.saveGlassConfig(
                uiState.value.glassConfig.copy(
                    wallpaperId = wp.id,
                    customWallpaperUri = null,
                    accentColorHex = if (uiState.value.glassConfig.appearanceMode == com.novanex.novaui.domain.models.AppearanceMode.ADAPTIVE) {
                        wp.accentHex
                    } else {
                        uiState.value.glassConfig.accentColorHex
                    }
                )
            )
            if (applyToSystem) {
                val ok = WallpaperHelper.applyBuiltInToSystemWallpaper(appContext, wp)
                showMessage(if (ok) "Applied ${wp.title} as system wallpaper." else "Saved in NOVA UI.")
            } else {
                showMessage("Wallpaper updated to ${wp.title}.")
            }
        }
    }

    fun applyPickedCustomWallpaper(uri: Uri, applyToSystem: Boolean = false) {
        viewModelScope.launch {
            val savedPath = WallpaperHelper.copyPickedWallpaperToInternal(appContext, uri)
            if (savedPath == null) {
                showMessage("Could not load selected image.")
                return@launch
            }
            val bmp = WallpaperHelper.loadCustomWallpaperBitmap(savedPath)
            _customWallpaper.value = bmp
            repository.saveGlassConfig(uiState.value.glassConfig.copy(customWallpaperUri = savedPath))
            if (applyToSystem) {
                WallpaperHelper.applyCustomFileToSystemWallpaper(appContext, savedPath)
            }
            showMessage("Custom wallpaper applied.")
        }
    }

    // Home screen / shortcuts / folders / dock mutations
    fun pinAppToHome(app: InstalledApp, pageIndex: Int = uiState.value.activePage) {
        viewModelScope.launch {
            repository.pinAppToHome(app, pageIndex)
            showMessage("${app.displayLabel} added to Page ${pageIndex + 1}.")
        }
    }

    fun removeShortcut(id: String) {
        viewModelScope.launch { repository.removeShortcut(id) }
    }

    fun moveShortcut(shortcutId: String, targetPosition: Int, pageIndex: Int) {
        viewModelScope.launch { repository.moveShortcut(shortcutId, targetPosition, pageIndex) }
    }

    fun pinAppToDock(app: InstalledApp) {
        viewModelScope.launch {
            repository.pinAppToDock(app, maxDockCount = uiState.value.homeSettings.dockCount)
            showMessage("${app.displayLabel} pinned to Dock.")
        }
    }

    fun removeDockItem(position: Int) {
        viewModelScope.launch { repository.removeDockItem(position) }
    }

    fun setAppHidden(app: InstalledApp, hidden: Boolean) {
        viewModelScope.launch {
            repository.setAppHidden(app.packageName, hidden)
            showMessage(if (hidden) "${app.displayLabel} hidden." else "${app.displayLabel} restored.")
        }
    }

    fun renameAppCustomLabel(packageName: String, customLabel: String?) {
        viewModelScope.launch {
            repository.setCustomAppLabel(packageName, customLabel)
            showMessage("Label updated.")
        }
    }

    fun createFolder(name: String, pageIndex: Int = uiState.value.activePage, initialApps: List<InstalledApp> = emptyList()) {
        viewModelScope.launch {
            repository.createFolder(name, pageIndex, initialApps)
            showMessage("Folder '$name' created.")
        }
    }

    fun addAppToFolder(folderId: String, app: InstalledApp) {
        viewModelScope.launch {
            repository.addAppToFolder(folderId, app)
            showMessage("Added ${app.displayLabel} to folder.")
        }
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        viewModelScope.launch { repository.removeAppFromFolder(folderId, packageName) }
    }

    fun renameFolder(folderId: String, name: String) {
        viewModelScope.launch { repository.renameFolder(folderId, name) }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            repository.deleteFolder(folderId)
            closeOverlay()
            showMessage("Folder deleted.")
        }
    }

    fun addPage() {
        val current = uiState.value.homeSettings.pageCount
        if (current < 6) {
            updateHomeSettings { it.copy(pageCount = current + 1) }
            showMessage("Added Page ${current + 1}.")
        }
    }

    fun removeLastPage() {
        val current = uiState.value.homeSettings.pageCount
        if (current > 1) {
            updateHomeSettings { it.copy(pageCount = current - 1) }
            if (uiState.value.activePage >= current - 1) {
                setActivePage(current - 2)
            }
            showMessage("Removed last page.")
        }
    }

    // Widgets
    fun addSmartWidget(type: SmartWidgetType, pageIndex: Int = uiState.value.activePage) {
        viewModelScope.launch {
            repository.addSmartWidget(type, pageIndex)
            showMessage("${type.label} added to Page ${pageIndex + 1}.")
            closeOverlay()
        }
    }

    fun onAndroidWidgetBound(appWidgetId: Int, info: AppWidgetProviderInfo) {
        val label = runCatching { info.loadLabel(appContext.packageManager)?.toString() }.getOrNull()
            ?: info.provider.className.substringAfterLast('.')
        val colSpan = (info.minWidth / 76).coerceIn(2, 4)
        val rowSpan = (info.minHeight / 76).coerceIn(1, 3)
        viewModelScope.launch {
            repository.addAndroidWidget(
                appWidgetId = appWidgetId,
                providerPackage = info.provider.packageName,
                providerClass = info.provider.className,
                label = label,
                pageIndex = uiState.value.activePage,
                colSpan = colSpan,
                rowSpan = rowSpan
            )
            showMessage("Added widget: $label")
            closeOverlay()
        }
    }

    fun resizeWidget(widgetId: String, colSpan: Int, rowSpan: Int) {
        viewModelScope.launch { repository.resizeWidget(widgetId, colSpan, rowSpan) }
    }

    fun removeWidget(widget: PlacedWidget) {
        viewModelScope.launch {
            if (widget.isAndroidAppWidget && widget.appWidgetId >= 0) {
                widgetManager.deleteAppWidgetId(widget.appWidgetId)
            }
            repository.removeWidget(widget.id)
        }
    }

    // Backup / Restore / Reset
    fun exportBackup() {
        viewModelScope.launch {
            val json = repository.exportConfigurationJson()
            _lastExportedJson.value = json
            showMessage("Configuration exported & snapshot saved.")
        }
    }

    fun importBackup(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importConfigurationJson(rawJson)
            if (res.isSuccess) {
                _customWallpaper.value = null
                refreshWeather()
                showMessage("Configuration imported successfully.")
            } else {
                showMessage("Import failed: ${res.exceptionOrNull()?.message ?: "Invalid JSON"}")
            }
        }
    }

    fun restorePreviousBackup() {
        viewModelScope.launch {
            val currentPrev = repository.previousBackupJson.stateIn(viewModelScope).value
            if (currentPrev.isNullOrBlank()) {
                showMessage("No previous snapshot available.")
                return@launch
            }
            val res = repository.importConfigurationJson(currentPrev)
            showMessage(if (res.isSuccess) "Previous configuration restored." else "Restore failed.")
        }
    }

    fun resetLauncher() {
        viewModelScope.launch {
            _customWallpaper.value = null
            repository.resetLauncher(_rawInstalledApps.value)
            _activePage.value = 0
            _editMode.value = false
            refreshWeather()
            showMessage("Launcher reset to NOVANEX defaults.")
        }
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    class Factory(
        private val context: Context,
        private val repository: LauncherRepository,
        private val appDiscovery: AppDiscoveryService,
        private val telemetry: DeviceTelemetryService,
        private val widgetManager: NovaAppWidgetManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(context, repository, appDiscovery, telemetry, widgetManager) as T
        }
    }
}
