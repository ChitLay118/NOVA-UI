package com.novanex.novaui.notification.model

enum class NotificationStyle(val label: String) {
    GLASS("Glass"),
    SOLID("Solid"),
    MINIMAL("Minimal")
}

enum class NotificationSortOrder(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First"),
    BY_APP("App Name")
}

enum class NotificationTimeFilter(val label: String) {
    ALL("All"),
    LAST_HOUR("1 Hour"),
    TODAY("Today")
}

data class NotificationAction(
    val title: String,
    val actionIndex: Int,
    val supportsRemoteInput: Boolean,
    val remoteInputLabel: String? = null
)

data class NotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String?,
    val text: String?,
    val subText: String?,
    val bigText: String?,
    val timestamp: Long,
    val isOngoing: Boolean,
    val isClearable: Boolean,
    val isGroupSummary: Boolean,
    val groupKey: String?,
    val category: String?,
    val channelId: String?,
    val hasContentIntent: Boolean,
    val actions: List<NotificationAction> = emptyList(),
    val isExpanded: Boolean = false
) {
    val displayTitle: String get() = title?.takeIf { it.isNotBlank() } ?: appName
    val compactBody: String? get() = text?.takeIf { it.isNotBlank() } ?: bigText?.takeIf { it.isNotBlank() }
    val expandedBody: String? get() = bigText?.takeIf { it.isNotBlank() } ?: text?.takeIf { it.isNotBlank() }
}

data class NotificationGroup(
    val packageName: String,
    val appName: String,
    val items: List<NotificationItem>,
    val latestTimestamp: Long,
    val isExpanded: Boolean = false
)

data class NotificationPrefs(
    val centerEnabled: Boolean = true,
    val showCountBadge: Boolean = true,
    val groupNotifications: Boolean = true,
    val sortOrder: NotificationSortOrder = NotificationSortOrder.NEWEST_FIRST,
    val showAppIcons: Boolean = true,
    val showAppName: Boolean = true,
    val showTimestamps: Boolean = true,
    val style: NotificationStyle = NotificationStyle.GLASS,
    val showContent: Boolean = true,
    val hideSensitiveContent: Boolean = false,
    val hideOnLockedDevice: Boolean = true,
    val historyEnabled: Boolean = false, // Strict opt-in privacy default
    val defaultExpanded: Boolean = false,
    val swipeToDismiss: Boolean = true,
    val confirmClearAll: Boolean = true,
    val hiddenPackages: Set<String> = emptySet()
)

sealed interface NotificationSubRoute {
    data object Home : NotificationSubRoute
    data object Permission : NotificationSubRoute
    data object History : NotificationSubRoute
    data object AppManagement : NotificationSubRoute
    data object Settings : NotificationSubRoute
}
