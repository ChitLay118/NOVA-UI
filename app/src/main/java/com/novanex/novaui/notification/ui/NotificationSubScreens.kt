package com.novanex.novaui.notification.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.ExpandableGlassSection
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.design.GlassSwitchRow
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.notification.database.NotificationHistoryEntity
import com.novanex.novaui.notification.model.NotificationPrefs
import com.novanex.novaui.notification.model.NotificationSortOrder
import com.novanex.novaui.notification.model.NotificationStyle
import com.novanex.novaui.notification.viewmodel.NotificationCenterUiState

@Composable
private fun SubScreenTopBar(title: String, subtitle: String, onBack: () -> Unit) {
    val g = LocalNovaGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularGlassIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBack
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = g.primaryText)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = g.secondaryText)
        }
    }
}

@Composable
fun NotificationPermissionScreen(
    hasAccess: Boolean,
    isConnected: Boolean,
    onOpenSettings: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val g = LocalNovaGlass.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SubScreenTopBar("Notification Access", "Explicit user authorization", onBack)
        GlassSurface(cornerRadius = g.cornerRadius, accentGlow = hasAccess) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = if (hasAccess) g.success else g.accent, modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            text = if (hasAccess) (if (isConnected) "Connected" else "Enabled (Connecting)") else "Not Enabled",
                            style = MaterialTheme.typography.titleLarge,
                            color = g.primaryText
                        )
                        Text(
                            text = "Local-only Android NotificationListenerService",
                            style = MaterialTheme.typography.labelSmall,
                            color = g.secondaryText
                        )
                    }
                }
                Text(
                    text = "Why it is needed: Android requires explicit permission before NOVA UI can show your active notifications inside the Glass Notification Center.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = g.primaryText
                )
                Text(
                    text = "Privacy guarantee: Notification content never leaves your device, is never uploaded to any server, and is never sent to any AI service.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = g.secondaryText
                )
                Text(
                    text = "How to revoke: Open Android Notification Access Settings below and toggle NOVA UI off at any time.",
                    style = MaterialTheme.typography.labelSmall,
                    color = g.secondaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth().testTag("notif_open_access_settings_button")
                ) {
                    Text("Open Notification Access Settings")
                }
                OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                    Text("Recheck Access Status")
                }
            }
        }
    }
}

@Composable
fun NotificationHistoryScreen(
    history: List<NotificationHistoryEntity>,
    historyEnabled: Boolean,
    onToggleHistory: (Boolean) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    val g = LocalNovaGlass.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(history, query) {
        if (query.isBlank()) history else history.filter {
            it.appName.contains(query, ignoreCase = true) ||
                (it.title?.contains(query, ignoreCase = true) == true) ||
                (it.content?.contains(query, ignoreCase = true) == true)
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SubScreenTopBar("Notification History", "Opt-in local Room archive", onBack)
        GlassSurface(cornerRadius = g.innerCornerRadius) {
            Column(modifier = Modifier.padding(14.dp)) {
                GlassSwitchRow(
                    title = "Save Notification History",
                    subtitle = "Disabled by default. Never stores PendingIntents or uploads data.",
                    checked = historyEnabled,
                    onCheckedChange = onToggleHistory
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearAll, modifier = Modifier.align(Alignment.End)) {
                        Text("Clear All History", color = g.danger)
                    }
                }
            }
        }

        GlassSurface(cornerRadius = 18.dp, strong = true) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search history...", color = g.secondaryText) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = g.accent) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = g.primaryText,
                    unfocusedTextColor = g.primaryText
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            NotificationEmptyState(
                title = if (historyEnabled) "No history recorded yet." else "History is disabled.",
                subtitle = if (historyEnabled) "New notifications received while enabled will appear here." else "Enable Save Notification History above to keep a local log."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(filtered, key = { it.id }) { entry ->
                    GlassSurface(cornerRadius = g.innerCornerRadius) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${entry.appName} · ${formatNotifTime(entry.receivedAtMs)}", style = MaterialTheme.typography.labelSmall, color = g.accent)
                                if (!entry.title.isNullOrBlank()) {
                                    Text(entry.title, style = MaterialTheme.typography.titleMedium, color = g.primaryText, maxLines = 1)
                                }
                                if (!entry.content.isNullOrBlank()) {
                                    Text(entry.content, style = MaterialTheme.typography.bodyMedium, color = g.secondaryText, maxLines = 2)
                                }
                            }
                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete history entry", tint = g.secondaryText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationAppManagementScreen(
    installedApps: List<InstalledApp>,
    hiddenPackages: Set<String>,
    activeCounts: Map<String, Int>,
    onTogglePackageHidden: (String) -> Unit,
    onOpenSystemSettings: (String) -> Unit,
    onBack: () -> Unit
) {
    val g = LocalNovaGlass.current
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SubScreenTopBar("App Visibility", "Hide inside NOVA UI or open OS settings", onBack)
        GlassSurface(cornerRadius = g.innerCornerRadius) {
            Text(
                text = "Hiding an app here only hides it inside NOVA UI. System notifications remain controlled by Android Settings.",
                style = MaterialTheme.typography.labelSmall,
                color = g.secondaryText,
                modifier = Modifier.padding(12.dp)
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(installedApps, key = { it.packageName }) { app ->
                val isHidden = app.packageName in hiddenPackages
                val count = activeCounts[app.packageName] ?: 0
                GlassSurface(cornerRadius = g.innerCornerRadius) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.displayLabel, style = MaterialTheme.typography.titleMedium, color = g.primaryText)
                            Text(
                                text = (if (isHidden) "Hidden in NOVA UI" else "Visible") + if (count > 0) " · $count active" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isHidden) g.danger else g.secondaryText
                            )
                        }
                        IconButton(onClick = { onTogglePackageHidden(app.packageName) }) {
                            Icon(
                                imageVector = if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (isHidden) "Show in NOVA UI" else "Hide in NOVA UI",
                                tint = if (isHidden) g.danger else g.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onOpenSystemSettings(app.packageName) }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open Android notification settings",
                                tint = g.primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationSettingsScreen(
    state: NotificationCenterUiState,
    onUpdatePrefs: ((NotificationPrefs) -> NotificationPrefs) -> Unit,
    onOpenPermission: () -> Unit,
    onOpenAppManagement: () -> Unit,
    onOpenHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    val p = state.prefs
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubScreenTopBar("Notification Settings", "Privacy, grouping & Glass style", onBack)

        ExpandableGlassSection("Permissions", if (state.hasAccess) "Access granted" else "Action needed", Icons.Rounded.NotificationsActive, true) {
            GlassActionChip(
                label = if (state.hasAccess) "Manage Notification Access" else "Enable Notification Access",
                onClick = onOpenPermission,
                selected = !state.hasAccess,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ExpandableGlassSection("General & Behavior", "Grouping, sorting, badges", Icons.Rounded.Settings, false) {
            GlassSwitchRow("Enable Notification Center", checked = p.centerEnabled) { v -> onUpdatePrefs { it.copy(centerEnabled = v) } }
            GlassSwitchRow("Show Count Badge", checked = p.showCountBadge) { v -> onUpdatePrefs { it.copy(showCountBadge = v) } }
            GlassSwitchRow("Group by App", checked = p.groupNotifications) { v -> onUpdatePrefs { it.copy(groupNotifications = v) } }
            GlassSwitchRow("Show App Icons", checked = p.showAppIcons) { v -> onUpdatePrefs { it.copy(showAppIcons = v) } }
            GlassSwitchRow("Show Timestamps", checked = p.showTimestamps) { v -> onUpdatePrefs { it.copy(showTimestamps = v) } }
            GlassSwitchRow("Expand by Default", checked = p.defaultExpanded) { v -> onUpdatePrefs { it.copy(defaultExpanded = v) } }
            GlassSwitchRow("Confirm Clear All", checked = p.confirmClearAll) { v -> onUpdatePrefs { it.copy(confirmClearAll = v) } }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NotificationSortOrder.entries) { order ->
                    GlassActionChip(order.label, selected = p.sortOrder == order, onClick = {
                        onUpdatePrefs { it.copy(sortOrder = order) }
                    })
                }
            }
        }

        ExpandableGlassSection("Card Appearance", "Style: ${p.style.label}", Icons.Rounded.Apps, false) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(NotificationStyle.entries) { style ->
                    GlassActionChip(style.label, selected = p.style == style, onClick = {
                        onUpdatePrefs { it.copy(style = style) }
                    })
                }
            }
        }

        ExpandableGlassSection("Privacy & History", "Local-only controls", Icons.Rounded.PrivacyTip, false) {
            GlassSwitchRow("Show Notification Content", checked = p.showContent) { v -> onUpdatePrefs { it.copy(showContent = v) } }
            GlassSwitchRow("Hide Sensitive Content", "Shows generic alert text instead", p.hideSensitiveContent) { v ->
                onUpdatePrefs { it.copy(hideSensitiveContent = v) }
            }
            GlassSwitchRow("Save Local History", "Disabled by default for privacy", p.historyEnabled) { v ->
                onUpdatePrefs { it.copy(historyEnabled = v) }
            }
            GlassActionChip("Open History", Icons.Rounded.History, onClick = onOpenHistory, modifier = Modifier.fillMaxWidth())
            GlassActionChip("Manage App Visibility", Icons.Rounded.Apps, onClick = onOpenAppManagement, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = onClearHistory, modifier = Modifier.fillMaxWidth()) {
                Text("Clear Stored History")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
