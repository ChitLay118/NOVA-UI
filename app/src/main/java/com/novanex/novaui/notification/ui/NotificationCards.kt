package com.novanex.novaui.notification.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassActionChip
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.notification.model.NotificationGroup
import com.novanex.novaui.notification.model.NotificationItem
import com.novanex.novaui.notification.model.NotificationPrefs
import com.novanex.novaui.notification.model.NotificationStyle
import com.novanex.novaui.services.AppDiscoveryService
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun NotificationHeader(
    notificationCount: Int,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    val g = LocalNovaGlass.current
    val now = remember { LocalDateTime.now() }
    val dateLabel = remember(now) { now.format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.getDefault())) }
    val timeLabel = remember(now) { now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineMedium,
                    color = g.primaryText
                )
                if (notificationCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = g.accent.copy(alpha = 0.20f)
                    ) {
                        Text(
                            text = "$notificationCount",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = g.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = "NOVA UI · $dateLabel · $timeLabel",
                style = MaterialTheme.typography.labelSmall,
                color = g.secondaryText
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CircularGlassIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Notification settings",
                onClick = onOpenSettings,
                modifier = Modifier.testTag("notif_settings_button")
            )
            CircularGlassIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close notification center",
                onClick = onClose,
                modifier = Modifier.testTag("notif_close_button")
            )
        }
    }
}

@Composable
fun NotificationGroupCard(
    group: NotificationGroup,
    prefs: NotificationPrefs,
    appDiscovery: AppDiscoveryService,
    onToggleGroup: () -> Unit,
    onDismissGroup: () -> Unit,
    onOpenItem: (String) -> Unit,
    onToggleExpandItem: (String) -> Unit,
    onDismissItem: (String) -> Unit,
    onActionClick: (String, Int) -> Unit,
    onSendReply: (String, Int, String) -> Unit
) {
    val g = LocalNovaGlass.current
    if (group.items.size == 1) {
        NotificationCard(
            item = group.items.first(),
            prefs = prefs,
            appDiscovery = appDiscovery,
            onOpen = { onOpenItem(group.items.first().key) },
            onToggleExpand = { onToggleExpandItem(group.items.first().key) },
            onDismiss = { onDismissItem(group.items.first().key) },
            onActionClick = { idx -> onActionClick(group.items.first().key, idx) },
            onSendReply = { idx, text -> onSendReply(group.items.first().key, idx, text) }
        )
        return
    }

    NotificationContainer(style = prefs.style) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleGroup)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (prefs.showAppIcons) {
                    AppBadgeIcon(packageName = group.packageName, label = group.appName, appDiscovery = appDiscovery)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (prefs.showAppName) "${group.appName} (${group.items.size})" else "${group.items.size} notifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = g.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (prefs.showTimestamps) {
                        Text(
                            text = formatNotifTime(group.latestTimestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = g.secondaryText
                        )
                    }
                }
                if (group.items.any { it.isClearable }) {
                    IconButton(onClick = onDismissGroup) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss group", tint = g.secondaryText, modifier = Modifier.size(18.dp))
                    }
                }
                Icon(
                    imageVector = if (group.isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (group.isExpanded) "Collapse group" else "Expand group",
                    tint = g.secondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = group.isExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    group.items.forEach { item ->
                        NotificationCard(
                            item = item,
                            prefs = prefs,
                            appDiscovery = appDiscovery,
                            compactNested = true,
                            onOpen = { onOpenItem(item.key) },
                            onToggleExpand = { onToggleExpandItem(item.key) },
                            onDismiss = { onDismissItem(item.key) },
                            onActionClick = { idx -> onActionClick(item.key, idx) },
                            onSendReply = { idx, text -> onSendReply(item.key, idx, text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCard(
    item: NotificationItem,
    prefs: NotificationPrefs,
    appDiscovery: AppDiscoveryService,
    compactNested: Boolean = false,
    onOpen: () -> Unit,
    onToggleExpand: () -> Unit,
    onDismiss: () -> Unit,
    onActionClick: (Int) -> Unit,
    onSendReply: (Int, String) -> Unit
) {
    val g = LocalNovaGlass.current
    var activeReplyActionIndex by remember(item.key) { mutableStateOf<Int?>(null) }
    var replyDraft by remember(item.key) { mutableStateOf("") }

    val redactBody = prefs.hideSensitiveContent || !prefs.showContent
    val displayBody = when {
        redactBody -> "You have a new notification."
        item.isExpanded -> item.expandedBody
        else -> item.compactBody
    }

    val contentBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = item.hasContentIntent, onClick = onOpen)
                .padding(horizontal = if (compactNested) 10.dp else 14.dp, vertical = if (compactNested) 10.dp else 12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                if (prefs.showAppIcons && !compactNested) {
                    AppBadgeIcon(packageName = item.packageName, label = item.appName, appDiscovery = appDiscovery)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (prefs.showAppName && !compactNested) item.appName else item.displayTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = g.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (prefs.showTimestamps) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatNotifTime(item.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = g.secondaryText
                            )
                        }
                    }

                    if (prefs.showAppName && !compactNested) {
                        Text(
                            text = if (prefs.hideSensitiveContent) item.appName else item.displayTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
                            color = g.primaryText,
                            maxLines = if (item.isExpanded) 3 else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!displayBody.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = displayBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = g.secondaryText,
                            maxLines = if (item.isExpanded) 10 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (item.isOngoing) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ongoing",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = g.accent.copy(alpha = 0.85f)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            imageVector = if (item.isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (item.isExpanded) "Collapse notification" else "Expand notification",
                            tint = g.secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (item.isClearable) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss notification",
                                tint = g.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = item.isExpanded && item.actions.isNotEmpty() && !redactBody) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(item.actions) { action ->
                            GlassActionChip(
                                label = action.title,
                                selected = activeReplyActionIndex == action.actionIndex,
                                onClick = {
                                    if (action.supportsRemoteInput) {
                                        activeReplyActionIndex = if (activeReplyActionIndex == action.actionIndex) null else action.actionIndex
                                    } else {
                                        onActionClick(action.actionIndex)
                                    }
                                }
                            )
                        }
                    }
                    activeReplyActionIndex?.let { actionIdx ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = replyDraft,
                                onValueChange = { replyDraft = it },
                                placeholder = { Text("Write a reply…", style = MaterialTheme.typography.bodyMedium) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            CircularGlassIconButton(
                                icon = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send reply",
                                tinted = true,
                                onClick = {
                                    if (replyDraft.isNotBlank()) {
                                        onSendReply(actionIdx, replyDraft)
                                        replyDraft = ""
                                        activeReplyActionIndex = null
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (compactNested) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (g.isDark) Color(0x6612151C) else Color(0x99FFFFFF),
            border = BorderStroke(0.5.dp, g.glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) { contentBlock() }
    } else {
        NotificationContainer(style = prefs.style) { contentBlock() }
    }
}

@Composable
private fun NotificationContainer(
    style: NotificationStyle,
    content: @Composable () -> Unit
) {
    val g = LocalNovaGlass.current
    when (style) {
        NotificationStyle.GLASS -> GlassSurface(cornerRadius = g.innerCornerRadius, modifier = Modifier.fillMaxWidth()) {
            content()
        }
        NotificationStyle.SOLID -> Surface(
            shape = RoundedCornerShape(g.innerCornerRadius),
            color = if (g.isDark) Color(0xFF1A1E27) else Color.White,
            border = BorderStroke(0.75.dp, g.glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) { content() }
        NotificationStyle.MINIMAL -> Surface(
            shape = RoundedCornerShape(g.innerCornerRadius),
            color = if (g.isDark) Color(0x33FFFFFF) else Color(0x14000000),
            modifier = Modifier.fillMaxWidth()
        ) { content() }
    }
}

@Composable
fun NotificationEmptyState(
    title: String = "You're all caught up.",
    subtitle: String = "Active notifications from your installed apps will appear here."
) {
    val g = LocalNovaGlass.current
    GlassSurface(cornerRadius = g.cornerRadius, modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(g.accent.copy(alpha = 0.14f))
            ) {
                Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = g.accent, modifier = Modifier.size(28.dp))
            }
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = g.primaryText, textAlign = TextAlign.Center)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = g.secondaryText, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AppBadgeIcon(packageName: String, label: String, appDiscovery: AppDiscoveryService) {
    val g = LocalNovaGlass.current
    var icon by remember(packageName) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(packageName) {
        val pkgApps = appDiscovery.discoverLaunchableApps()
        val match = pkgApps.firstOrNull { it.packageName == packageName }
        if (match != null) {
            icon = appDiscovery.loadAppIcon(match.packageName, match.activityName)
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(g.accent.copy(alpha = 0.18f))
    ) {
        val loaded = icon
        if (loaded != null) {
            Image(bitmap = loaded, contentDescription = label, contentScale = ContentScale.Crop, modifier = Modifier.size(34.dp))
        } else {
            Text(
                text = label.take(1).uppercase(),
                color = g.accent,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatNotifTime(timestampMs: Long): String {
    return runCatching {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestampMs), ZoneId.systemDefault())
        dt.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    }.getOrDefault("")
}
