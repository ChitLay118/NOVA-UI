package com.novanex.novaui

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novanex.novaui.controlcenter.NovaControlCenterViewModel
import com.novanex.novaui.controlcenter.NovaGlassControlCenter
import com.novanex.novaui.core.design.NovaWallpaperBackground
import com.novanex.novaui.core.theme.NovaTheme
import com.novanex.novaui.customization.CustomizationCenterOverlay
import com.novanex.novaui.customization.wallpaper.WallpaperPickerOverlay
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.LauncherOverlay
import com.novanex.novaui.domain.models.NovaWallpapers
import com.novanex.novaui.gestures.NovaGestureConfig
import com.novanex.novaui.integration.NovaPanelNavigation
import com.novanex.novaui.integration.NovaSystemBarController
import com.novanex.novaui.launcher.LauncherViewModel
import com.novanex.novaui.launcher.drawer.AppDrawerSheet
import com.novanex.novaui.launcher.folders.FolderOverlayDialog
import com.novanex.novaui.launcher.home.HomeScreen
import com.novanex.novaui.launcher.home.OverviewOverlay
import com.novanex.novaui.notification.ui.NotificationCenterOverlay
import com.novanex.novaui.notification.viewmodel.NotificationCenterViewModel
import com.novanex.novaui.statusbar.NovaStatusBarViewModel
import com.novanex.novaui.widgets.WidgetPickerOverlay

class MainActivity : ComponentActivity() {

    private val app by lazy { application as LauncherApplication }

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.Factory(
            context = applicationContext,
            repository = app.repository,
            appDiscovery = app.appDiscoveryService,
            telemetry = app.telemetryService,
            widgetManager = app.widgetManager
        )
    }

    private val notificationViewModel: NotificationCenterViewModel by viewModels {
        NotificationCenterViewModel.Factory(
            context = applicationContext,
            notificationRepo = app.notificationRepository,
            historyRepo = app.notificationHistoryRepository,
            preferences = app.notificationPreferences
        )
    }

    private val statusBarViewModel: NovaStatusBarViewModel by viewModels {
        NovaStatusBarViewModel.Factory(app.systemStatusRepository)
    }

    private val controlCenterViewModel: NovaControlCenterViewModel by viewModels {
        NovaControlCenterViewModel.Factory(app.controlRepository)
    }

    private val systemBarController = NovaSystemBarController()
    private var lastHideSystemStatusBar: Boolean = true
    private var lastIsDarkTheme: Boolean = true

    private var pendingWidgetId: Int = -1
    private var pendingWidgetInfo: AppWidgetProviderInfo? = null

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val info = pendingWidgetInfo
        val widgetId = pendingWidgetId
        pendingWidgetInfo = null
        pendingWidgetId = -1
        if (result.resultCode == Activity.RESULT_OK && widgetId >= 0 && info != null) {
            viewModel.onAndroidWidgetBound(widgetId, info)
        } else if (widgetId >= 0) {
            app.widgetManager.deleteAppWidgetId(widgetId)
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val pkg = intent?.data?.schemeSpecificPart ?: return
            viewModel.onPackageChanged(pkg)
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshBattery()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        runCatching {
            ContextCompat.registerReceiver(
                this,
                packageReceiver,
                pkgFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        runCatching {
            ContextCompat.registerReceiver(
                this,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val notifState by notificationViewModel.uiState.collectAsStateWithLifecycle()
            val statusBarState by statusBarViewModel.statusState.collectAsStateWithLifecycle()
            val controlCenterState by controlCenterViewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(state.statusMessage) {
                state.statusMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearMessage()
                }
            }

            LaunchedEffect(notifState.feedbackMessage) {
                notifState.feedbackMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    notificationViewModel.clearFeedback()
                }
            }

            NovaTheme(glassConfig = state.glassConfig) {
                val activeWallpaper = remember(state.glassConfig.wallpaperId) {
                    NovaWallpapers.byId(state.glassConfig.wallpaperId)
                }
                val isDarkEffective = when (state.glassConfig.appearanceMode) {
                    AppearanceMode.DARK_AMOLED_GLASS -> true
                    AppearanceMode.LIGHT_GLASS -> false
                    AppearanceMode.ADAPTIVE -> activeWallpaper.isDark
                }
                val panelDurationMs = remember(state.statusBarConfig.gestureAnimationSpeed) {
                    NovaGestureConfig.fromStatusBarConfig(state.statusBarConfig).panelAnimationDurationMs
                }

                LaunchedEffect(state.statusBarConfig.enabled, isDarkEffective) {
                    lastHideSystemStatusBar = state.statusBarConfig.enabled
                    lastIsDarkTheme = isDarkEffective
                    systemBarController.applyLauncherBarPolicy(
                        activity = this@MainActivity,
                        hideSystemStatusBar = state.statusBarConfig.enabled,
                        isDarkTheme = isDarkEffective
                    )
                }

                val overlayActive = state.overlay !is LauncherOverlay.None

                Box(modifier = Modifier.fillMaxSize()) {
                    NovaWallpaperBackground(
                        wallpaper = activeWallpaper,
                        customBitmap = state.customWallpaperBitmap,
                        blurIntensity = state.glassConfig.blurIntensity,
                        backgroundDim = state.glassConfig.backgroundDim,
                        extraBlurDp = if (overlayActive) 10.dp else 0.dp
                    )

                    HomeScreen(
                        state = state,
                        statusBarState = statusBarState,
                        notificationCount = notifState.totalVisibleCount,
                        showNotificationBadge = notifState.prefs.showCountBadge && notifState.prefs.centerEnabled,
                        appDiscovery = app.appDiscoveryService,
                        widgetManager = app.widgetManager,
                        onPageChanged = { viewModel.setActivePage(it) },
                        onLaunchApp = { pkg, act -> viewModel.launchApp(pkg, act) },
                        onOpenOverlay = { viewModel.setOverlay(it) },
                        onExecuteSwipeUp = { viewModel.executeGesture(state.homeSettings.gestureSwipeUp) },
                        onExecuteSwipeDown = { viewModel.executeGesture(state.homeSettings.gestureSwipeDown) },
                        onExecuteDoubleTap = { viewModel.executeGesture(state.homeSettings.gestureDoubleTap) },
                        onExecutePinch = { viewModel.executeGesture(state.homeSettings.gesturePinch) },
                        onExecuteLongPress = { viewModel.executeGesture(state.homeSettings.gestureLongPress) },
                        onSetEditMode = { viewModel.setEditMode(it) },
                        onRemoveShortcut = { viewModel.removeShortcut(it) },
                        onMoveShortcut = { id, pos, page -> viewModel.moveShortcut(id, pos, page) },
                        onRemoveDockItem = { viewModel.removeDockItem(it) },
                        onCreateFolder = { viewModel.createFolder(it) },
                        onResizeWidget = { id, c, r -> viewModel.resizeWidget(id, c, r) },
                        onRemoveWidget = { viewModel.removeWidget(it) },
                        onOpenDefaultLauncherPicker = { app.appDiscoveryService.openDefaultLauncherPicker() }
                    )

                    // Overlays with smooth glass transitions
                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.AppDrawer,
                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                    ) {
                        AppDrawerSheet(
                            apps = state.installedApps,
                            folders = state.folders,
                            homeSettings = state.homeSettings,
                            appDiscovery = app.appDiscoveryService,
                            onClose = { viewModel.closeOverlay() },
                            onLaunchApp = { viewModel.launchApp(it.packageName, it.activityName) },
                            onPinToHome = { viewModel.pinAppToHome(it) },
                            onPinToDock = { viewModel.pinAppToDock(it) },
                            onAddToFolder = { fid, appItem -> viewModel.addAppToFolder(fid, appItem) },
                            onToggleHidden = { appItem, hidden -> viewModel.setAppHidden(appItem, hidden) },
                            onRenameApp = { appItem, newLabel -> viewModel.renameAppCustomLabel(appItem.packageName, newLabel) },
                            onOpenAppInfo = { app.appDiscoveryService.openAppInfo(it.packageName) },
                            onUninstall = { app.appDiscoveryService.requestUninstall(it.packageName) }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.ControlPanel,
                        enter = NovaPanelNavigation.topPanelEnter(panelDurationMs),
                        exit = NovaPanelNavigation.topPanelExit(panelDurationMs)
                    ) {
                        NovaGlassControlCenter(
                            uiState = controlCenterState,
                            statusBarState = statusBarState,
                            statusBarConfig = state.statusBarConfig,
                            currentAppearanceMode = state.glassConfig.appearanceMode,
                            backgroundDim = state.glassConfig.backgroundDim,
                            onTileClick = { type ->
                                controlCenterViewModel.onTileClicked(type) {
                                    val entries = AppearanceMode.entries
                                    val next = entries[(entries.indexOf(state.glassConfig.appearanceMode) + 1) % entries.size]
                                    viewModel.updateGlassConfig { it.copy(appearanceMode = next) }
                                }
                            },
                            onBrightnessChange = { controlCenterViewModel.onBrightnessChanged(it) },
                            onBrightnessChangeFinished = { controlCenterViewModel.onBrightnessChangeFinished() },
                            onVolumeChange = { controlCenterViewModel.onVolumeChanged(it) },
                            onOpenDisplaySettings = { controlCenterViewModel.openDisplaySettings() },
                            onOpenSoundPanel = { controlCenterViewModel.openSoundPanel() },
                            onOpenSystemSettings = { controlCenterViewModel.openSystemSettings() },
                            onToggleExpandFullHeight = { controlCenterViewModel.setExpandedFullHeight(it) },
                            onSwitchToNotifications = { viewModel.setOverlay(LauncherOverlay.NotificationCenter) },
                            onRefresh = { controlCenterViewModel.refresh(state.glassConfig.appearanceMode) },
                            onClose = {
                                controlCenterViewModel.setExpandedFullHeight(false)
                                viewModel.closeOverlay()
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.Customization,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        CustomizationCenterOverlay(
                            state = state,
                            onUpdateGlass = { viewModel.updateGlassConfig(it) },
                            onUpdateHome = { viewModel.updateHomeSettings(it) },
                            onUpdateStatusBar = { viewModel.updateStatusBarConfig(it) },
                            onOpenWallpapers = { viewModel.setOverlay(LauncherOverlay.WallpaperPicker) },
                            onOpenWidgets = { viewModel.setOverlay(LauncherOverlay.WidgetPicker) },
                            onOpenNotificationCenter = { viewModel.setOverlay(LauncherOverlay.NotificationCenter) },
                            onOpenControlCenter = {
                                controlCenterViewModel.refresh(state.glassConfig.appearanceMode)
                                viewModel.setOverlay(LauncherOverlay.ControlPanel)
                            },
                            onAddPage = { viewModel.addPage() },
                            onRemovePage = { viewModel.removeLastPage() },
                            onExportBackup = { viewModel.exportBackup() },
                            onImportBackup = { viewModel.importBackup(it) },
                            onRestorePrevious = { viewModel.restorePreviousBackup() },
                            onResetLauncher = { viewModel.resetLauncher() },
                            onOpenDefaultLauncherPicker = { app.appDiscoveryService.openDefaultLauncherPicker() },
                            onCopyMessage = { viewModel.showMessage(it) },
                            onClose = { viewModel.closeOverlay() }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.NotificationCenter,
                        enter = NovaPanelNavigation.topPanelEnter(panelDurationMs),
                        exit = NovaPanelNavigation.topPanelExit(panelDurationMs)
                    ) {
                        NotificationCenterOverlay(
                            state = notifState,
                            viewModel = notificationViewModel,
                            installedApps = state.installedApps,
                            appDiscovery = app.appDiscoveryService,
                            statusBarConfig = state.statusBarConfig,
                            onSwitchToControlCenter = {
                                controlCenterViewModel.refresh(state.glassConfig.appearanceMode)
                                viewModel.setOverlay(LauncherOverlay.ControlPanel)
                            },
                            onClose = { viewModel.closeOverlay() }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.WallpaperPicker,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        WallpaperPickerOverlay(
                            selectedWallpaperId = state.glassConfig.wallpaperId,
                            hasCustomWallpaper = state.glassConfig.customWallpaperUri != null,
                            onSelectBuiltIn = { id, sys -> viewModel.selectBuiltInWallpaper(id, sys) },
                            onSelectCustomUri = { uri, sys -> viewModel.applyPickedCustomWallpaper(uri, sys) },
                            onClose = { viewModel.closeOverlay() }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.WidgetPicker,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        WidgetPickerOverlay(
                            providers = state.availableWidgetProviders,
                            onAddSmartWidget = { viewModel.addSmartWidget(it) },
                            onRequestAndroidWidget = { provider ->
                                val id = app.widgetManager.allocateAppWidgetId()
                                if (app.widgetManager.tryBindWidget(id, provider.info)) {
                                    viewModel.onAndroidWidgetBound(id, provider.info)
                                } else {
                                    pendingWidgetId = id
                                    pendingWidgetInfo = provider.info
                                    bindWidgetLauncher.launch(app.widgetManager.createBindIntent(id, provider.info))
                                }
                            },
                            onClose = { viewModel.closeOverlay() }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.overlay is LauncherOverlay.Overview,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        OverviewOverlay(
                            state = state,
                            onJumpToPage = { viewModel.setActivePage(it) },
                            onAddPage = { viewModel.addPage() },
                            onEnterEditMode = { viewModel.setEditMode(true) },
                            onOpenOverlay = { viewModel.setOverlay(it) },
                            onClose = { viewModel.closeOverlay() }
                        )
                    }

                    val folderOverlay = state.overlay as? LauncherOverlay.FolderDialog
                    if (folderOverlay != null) {
                        val folder = state.folders.firstOrNull { it.id == folderOverlay.folderId }
                        if (folder != null) {
                            FolderOverlayDialog(
                                folder = folder,
                                allApps = state.installedApps,
                                appDiscovery = app.appDiscoveryService,
                                onDismiss = { viewModel.closeOverlay() },
                                onLaunchApp = { pkg, act -> viewModel.launchApp(pkg, act) },
                                onRename = { viewModel.renameFolder(folder.id, it) },
                                onDeleteFolder = { viewModel.deleteFolder(folder.id) },
                                onAddApp = { viewModel.addAppToFolder(folder.id, it) },
                                onRemoveApp = { viewModel.removeAppFromFolder(folder.id, it) }
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
                    ) { data ->
                        Snackbar(snackbarData = data)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        app.widgetManager.startListening()
        statusBarViewModel.onStart()
    }

    override fun onStop() {
        app.widgetManager.stopListening()
        statusBarViewModel.onStop()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeRefresh()
        notificationViewModel.refreshAccessStatus()
        statusBarViewModel.onResume()
        controlCenterViewModel.refresh(viewModel.uiState.value.glassConfig.appearanceMode)
        systemBarController.applyLauncherBarPolicy(
            activity = this,
            hideSystemStatusBar = lastHideSystemStatusBar,
            isDarkTheme = lastIsDarkTheme
        )
    }

    override fun onPause() {
        systemBarController.restoreSystemBars(this, lastIsDarkTheme)
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            systemBarController.applyLauncherBarPolicy(
                activity = this,
                hideSystemStatusBar = lastHideSystemStatusBar,
                isDarkTheme = lastIsDarkTheme
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing HOME button while inside NOVA UI cleanly returns to Page 0 and closes overlays
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            controlCenterViewModel.setExpandedFullHeight(false)
            viewModel.closeOverlay()
            viewModel.setEditMode(false)
            viewModel.setActivePage(0)
        }
    }

    override fun onDestroy() {
        systemBarController.restoreSystemBars(this, lastIsDarkTheme)
        runCatching { unregisterReceiver(packageReceiver) }
        runCatching { unregisterReceiver(batteryReceiver) }
        super.onDestroy()
    }
}
