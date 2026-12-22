package com.novanex.novaui.notification.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.domain.models.StatusBarConfig
import com.novanex.novaui.gestures.NovaGestureConfig
import com.novanex.novaui.gestures.novaPanelVerticalGestures
import com.novanex.novaui.notification.model.NotificationSubRoute
import com.novanex.novaui.notification.model.NotificationTimeFilter
import com.novanex.novaui.notification.viewmodel.NotificationCenterUiState
import com.novanex.novaui.notification.viewmodel.NotificationCenterViewModel
import com.novanex.novaui.services.AppDiscoveryService

@Composable
fun NotificationCenterOverlay(
    state: NotificationCenterUiState,
    viewModel: NotificationCenterViewModel,
    installedApps: List<InstalledApp>,
    appDiscovery: AppDiscoveryService,
    statusBarConfig: StatusBarConfig = StatusBarConfig(),
    onSwitchToControlCenter: (() -> Unit)? = null,
    onClose: () -> Unit
) {
    BackHandler {
        if (!viewModel.navigateBackSubRoute()) {
            onClose()
        }
    }

    val g = LocalNovaGlass.current
    val gestureConfig = NovaGestureConfig.fromStatusBarConfig(statusBarConfig)
    var showClearConfirm by remember { mutableStateOf(false) }

    val backdropColor = if (g.isDark) Color(0xF50B0E14) else Color(0xF5EFF3F9)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
            .clickable(enabled = false) {}
            .windowInsetsPadding(if (statusBarConfig.enabled) WindowInsets.displayCutout else WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            when (state.subRoute) {
                NotificationSubRoute.Home -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .novaPanelVerticalGestures(
                                config = gestureConfig,
                                onSwipeUpClose = onClose
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(g.primaryText.copy(alpha = 0.22f))
                                .align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        NotificationHeader(
                            notificationCount = state.totalVisibleCount,
                            onOpenSettings = { viewModel.setSubRoute(NotificationSubRoute.Settings) },
                            onClose = onClose
                        )
                    }

                    if (onSwitchToControlCenter != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassActionChip(
                            label = "Control Center",
                            icon = Icons.Rounded.Tune,
                            onClick = onSwitchToControlCenter,
                            modifier = Modifier.testTag("notif_switch_to_cc")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (!state.hasAccess) {
                        NotificationEmptyState(
                            title = "Notification access required",
                            subtitle = "Enable access in Android Settings to view and manage real notifications inside NOVA UI."
                        )
                        Button(
                            onClick = { viewModel.setSubRoute(NotificationSubRoute.Permission) },
                            modifier = Modifier.fillMaxWidth().testTag("notif_setup_access_button")
                        ) {
                            Text("Set Up Notification Access")
                        }
                    } else {
                        // Search bar
                        GlassSurface(cornerRadius = 18.dp, strong = true, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                placeholder = { Text("Search notifications...", color = g.secondaryText, style = MaterialTheme.typography.bodyMedium) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = g.accent, modifier = Modifier.size(20.dp)) },
                                trailingIcon = {
                                    if (state.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = g.secondaryText)
                                        }
                                    }
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = g.primaryText),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = g.primaryText,
                                    unfocusedTextColor = g.primaryText
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("notif_search_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Time filter chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(NotificationTimeFilter.entries) { tf ->
                                GlassActionChip(
                                    label = tf.label,
                                    selected = state.timeFilter == tf,
                                    onClick = { viewModel.setTimeFilter(tf) }
                                )
                            }
                            if (state.selectedAppFilter != null) {
                                item {
                                    GlassActionChip(
                                        label = "Clear App",
                                        selected = true,
                                        onClick = { viewModel.setAppFilter(null) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (state.items.isEmpty()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                NotificationEmptyState()
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (state.prefs.groupNotifications) {
                                    items(state.groups, key = { it.packageName }) { group ->
                                        NotificationGroupCard(
                                            group = group,
                                            prefs = state.prefs,
                                            appDiscovery = appDiscovery,
                                            onToggleGroup = { viewModel.toggleGroupExpanded(group.packageName) },
                                            onDismissGroup = { viewModel.dismissGroup(group) },
                                            onOpenItem = { viewModel.openNotification(it) },
                                            onToggleExpandItem = { viewModel.toggleItemExpanded(it) },
                                            onDismissItem = { viewModel.dismissNotification(it) },
                                            onActionClick = { key, idx -> viewModel.executeAction(key, idx) },
                                            onSendReply = { key, idx, text -> viewModel.sendReply(key, idx, text) }
                                        )
                                    }
                                } else {
                                    items(state.items, key = { it.key }) { item ->
                                        NotificationCard(
                                            item = item,
                                            prefs = state.prefs,
                                            appDiscovery = appDiscovery,
                                            onOpen = { viewModel.openNotification(item.key) },
                                            onToggleExpand = { viewModel.toggleItemExpanded(item.key) },
                                            onDismiss = { viewModel.dismissNotification(item.key) },
                                            onActionClick = { idx -> viewModel.executeAction(item.key, idx) },
                                            onSendReply = { idx, text -> viewModel.sendReply(item.key, idx, text) }
                                        )
                                    }
                                }
                                item { Spacer(modifier = Modifier.height(8.dp)) }
                            }
                        }

                        // Footer Controls
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassActionChip(
                                label = "Clear All",
                                icon = Icons.Rounded.DeleteSweep,
                                onClick = {
                                    if (state.prefs.confirmClearAll) showClearConfirm = true else viewModel.clearAll()
                                },
                                modifier = Modifier.weight(1f).testTag("notif_clear_all_button")
                            )
                            GlassActionChip(
                                label = "History",
                                icon = Icons.Rounded.History,
                                onClick = { viewModel.setSubRoute(NotificationSubRoute.History) },
                                modifier = Modifier.weight(1f)
                            )
                            GlassActionChip(
                                label = "Apps",
                                icon = Icons.Rounded.Apps,
                                onClick = { viewModel.setSubRoute(NotificationSubRoute.AppManagement) },
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                    }
                }

                NotificationSubRoute.Permission -> NotificationPermissionScreen(
                    hasAccess = state.hasAccess,
                    isConnected = state.isConnected,
                    onOpenSettings = { viewModel.openAccessSettings() },
                    onRefresh = { viewModel.refreshAccessStatus() },
                    onBack = { viewModel.setSubRoute(NotificationSubRoute.Home) }
                )

                NotificationSubRoute.History -> NotificationHistoryScreen(
                    history = state.history,
                    historyEnabled = state.prefs.historyEnabled,
                    onToggleHistory = { enabled -> viewModel.updatePrefs { it.copy(historyEnabled = enabled) } },
                    onDeleteEntry = { viewModel.deleteHistoryEntry(it) },
                    onClearAll = { viewModel.clearAllHistory() },
                    onBack = { viewModel.setSubRoute(NotificationSubRoute.Home) }
                )

                NotificationSubRoute.AppManagement -> NotificationAppManagementScreen(
                    installedApps = installedApps,
                    hiddenPackages = state.prefs.hiddenPackages,
                    activeCounts = state.items.groupingBy { it.packageName }.eachCount(),
                    onTogglePackageHidden = { viewModel.togglePackageHidden(it) },
                    onOpenSystemSettings = { viewModel.openAppSystemNotificationSettings(it) },
                    onBack = { viewModel.setSubRoute(NotificationSubRoute.Home) }
                )

                NotificationSubRoute.Settings -> NotificationSettingsScreen(
                    state = state,
                    onUpdatePrefs = { viewModel.updatePrefs(it) },
                    onOpenPermission = { viewModel.setSubRoute(NotificationSubRoute.Permission) },
                    onOpenAppManagement = { viewModel.setSubRoute(NotificationSubRoute.AppManagement) },
                    onOpenHistory = { viewModel.setSubRoute(NotificationSubRoute.History) },
                    onClearHistory = { viewModel.clearAllHistory() },
                    onBack = { viewModel.setSubRoute(NotificationSubRoute.Home) }
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all notifications?") },
            text = { Text("Dismisses all clearable notifications. Ongoing and protected system notifications remain.") },
            confirmButton = {
                Button(onClick = { viewModel.clearAll(); showClearConfirm = false }) { Text("Clear All") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
