package com.novanex.novaui.notification.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.novanex.novaui.notification.data.NotificationHistoryRepository
import com.novanex.novaui.notification.data.NovaNotificationRepository
import com.novanex.novaui.notification.database.NotificationHistoryEntity
import com.novanex.novaui.notification.model.NotificationGroup
import com.novanex.novaui.notification.model.NotificationItem
import com.novanex.novaui.notification.model.NotificationPrefs
import com.novanex.novaui.notification.model.NotificationSortOrder
import com.novanex.novaui.notification.model.NotificationSubRoute
import com.novanex.novaui.notification.model.NotificationTimeFilter
import com.novanex.novaui.notification.preferences.NotificationPreferences
import com.novanex.novaui.notification.service.NovaNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotificationCenterUiState(
    val hasAccess: Boolean = false,
    val isConnected: Boolean = false,
    val prefs: NotificationPrefs = NotificationPrefs(),
    val items: List<NotificationItem> = emptyList(),
    val groups: List<NotificationGroup> = emptyList(),
    val totalVisibleCount: Int = 0,
    val history: List<NotificationHistoryEntity> = emptyList(),
    val searchQuery: String = "",
    val timeFilter: NotificationTimeFilter = NotificationTimeFilter.ALL,
    val selectedAppFilter: String? = null,
    val subRoute: NotificationSubRoute = NotificationSubRoute.Home,
    val feedbackMessage: String? = null
)

class NotificationCenterViewModel(
    private val appContext: Context,
    private val notificationRepo: NovaNotificationRepository,
    private val historyRepo: NotificationHistoryRepository,
    private val preferences: NotificationPreferences
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _timeFilter = MutableStateFlow(NotificationTimeFilter.ALL)
    private val _selectedAppFilter = MutableStateFlow<String?>(null)
    private val _expandedKeys = MutableStateFlow<Set<String>>(emptySet())
    private val _expandedGroups = MutableStateFlow<Set<String>>(emptySet())
    private val _subRoute = MutableStateFlow<NotificationSubRoute>(NotificationSubRoute.Home)
    private val _feedback = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NotificationCenterUiState> = combine(
        listOf(
            notificationRepo.hasAccess,
            notificationRepo.isListenerConnected,
            notificationRepo.notifications,
            preferences.prefs,
            historyRepo.history,
            _searchQuery,
            _timeFilter,
            _selectedAppFilter,
            _expandedKeys,
            _expandedGroups,
            _subRoute,
            _feedback
        )
    ) { arr ->
        val hasAccess = arr[0] as Boolean
        val isConnected = arr[1] as Boolean
        @Suppress("UNCHECKED_CAST")
        val rawItems = arr[2] as List<NotificationItem>
        val prefs = arr[3] as NotificationPrefs
        @Suppress("UNCHECKED_CAST")
        val history = arr[4] as List<NotificationHistoryEntity>
        val query = arr[5] as String
        val timeFilter = arr[6] as NotificationTimeFilter
        val appFilter = arr[7] as String?
        @Suppress("UNCHECKED_CAST")
        val expandedKeys = arr[8] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val expandedGroups = arr[9] as Set<String>
        val route = arr[10] as NotificationSubRoute
        val feedback = arr[11] as String?

        val now = System.currentTimeMillis()
        val visible = rawItems
            .filter { it.packageName !in prefs.hiddenPackages }
            .filter { item ->
                when (timeFilter) {
                    NotificationTimeFilter.ALL -> true
                    NotificationTimeFilter.LAST_HOUR -> now - item.timestamp <= 3_600_000L
                    NotificationTimeFilter.TODAY -> now - item.timestamp <= 86_400_000L
                }
            }
            .filter { item -> appFilter == null || item.packageName == appFilter }
            .filter { item ->
                if (query.isBlank()) true else {
                    item.appName.contains(query, ignoreCase = true) ||
                        (item.title?.contains(query, ignoreCase = true) == true) ||
                        (if (prefs.showContent && !prefs.hideSensitiveContent) {
                            item.compactBody?.contains(query, ignoreCase = true) == true
                        } else false)
                }
            }
            .map { item ->
                item.copy(isExpanded = if (prefs.defaultExpanded) item.key !in expandedKeys else item.key in expandedKeys)
            }

        val sorted = when (prefs.sortOrder) {
            NotificationSortOrder.NEWEST_FIRST -> visible.sortedByDescending { it.timestamp }
            NotificationSortOrder.OLDEST_FIRST -> visible.sortedBy { it.timestamp }
            NotificationSortOrder.BY_APP -> visible.sortedWith(compareBy<NotificationItem> { it.appName.lowercase() }.thenByDescending { it.timestamp })
        }

        val groups = sorted
            .groupBy { it.packageName }
            .map { (pkg, list) ->
                NotificationGroup(
                    packageName = pkg,
                    appName = list.first().appName,
                    items = list,
                    latestTimestamp = list.maxOfOrNull { it.timestamp } ?: 0L,
                    isExpanded = pkg in expandedGroups || list.size == 1
                )
            }
            .let { list ->
                when (prefs.sortOrder) {
                    NotificationSortOrder.NEWEST_FIRST -> list.sortedByDescending { it.latestTimestamp }
                    NotificationSortOrder.OLDEST_FIRST -> list.sortedBy { it.latestTimestamp }
                    NotificationSortOrder.BY_APP -> list.sortedBy { it.appName.lowercase() }
                }
            }

        NotificationCenterUiState(
            hasAccess = hasAccess,
            isConnected = isConnected,
            prefs = prefs,
            items = sorted,
            groups = groups,
            totalVisibleCount = rawItems.count { it.packageName !in prefs.hiddenPackages },
            history = history,
            searchQuery = query,
            timeFilter = timeFilter,
            selectedAppFilter = appFilter,
            subRoute = route,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotificationCenterUiState()
    )

    init {
        refreshAccessStatus()
    }

    fun refreshAccessStatus() {
        val granted = NovaNotificationListenerService.isNotificationAccessGranted(appContext)
        notificationRepo.setAccessState(granted)
    }

    fun setSubRoute(route: NotificationSubRoute) {
        _subRoute.value = route
    }

    fun navigateBackSubRoute(): Boolean {
        return if (_subRoute.value != NotificationSubRoute.Home) {
            _subRoute.value = NotificationSubRoute.Home
            true
        } else {
            false
        }
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setTimeFilter(filter: NotificationTimeFilter) {
        _timeFilter.value = filter
    }

    fun setAppFilter(pkg: String?) {
        _selectedAppFilter.value = pkg
    }

    fun toggleItemExpanded(key: String) {
        val current = _expandedKeys.value.toMutableSet()
        if (!current.add(key)) current.remove(key)
        _expandedKeys.value = current
    }

    fun toggleGroupExpanded(packageName: String) {
        val current = _expandedGroups.value.toMutableSet()
        if (!current.add(packageName)) current.remove(packageName)
        _expandedGroups.value = current
    }

    fun openNotification(key: String) {
        val ok = notificationRepo.openNotification(key)
        if (!ok) _feedback.value = "Notification shortcut is unavailable or expired."
    }

    fun dismissNotification(key: String) {
        notificationRepo.dismiss(key)
    }

    fun dismissGroup(group: NotificationGroup) {
        group.items.filter { it.isClearable }.forEach { notificationRepo.dismiss(it.key) }
    }

    fun clearAll() {
        notificationRepo.clearAllClearable()
        _feedback.value = "Cleared eligible notifications."
    }

    fun executeAction(key: String, actionIndex: Int) {
        val ok = notificationRepo.executeAction(key, actionIndex)
        if (!ok) _feedback.value = "Action is unavailable or expired."
    }

    fun sendReply(key: String, actionIndex: Int, text: String) {
        val ok = notificationRepo.sendRemoteReply(appContext, key, actionIndex, text)
        _feedback.value = if (ok) "Reply sent." else "Unable to send reply."
    }

    fun updatePrefs(transform: (NotificationPrefs) -> NotificationPrefs) {
        viewModelScope.launch {
            preferences.update(transform)
        }
    }

    fun togglePackageHidden(packageName: String) {
        viewModelScope.launch {
            preferences.update { prefs ->
                val next = prefs.hiddenPackages.toMutableSet()
                if (!next.add(packageName)) next.remove(packageName)
                prefs.copy(hiddenPackages = next)
            }
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch { historyRepo.deleteEntry(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepo.clearAll()
            _feedback.value = "Notification history cleared."
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun openAccessSettings() {
        NovaNotificationListenerService.openNotificationAccessSettings(appContext)
    }

    fun openAppSystemNotificationSettings(packageName: String) {
        NovaNotificationListenerService.openAppNotificationSettings(appContext, packageName)
    }

    class Factory(
        private val context: Context,
        private val notificationRepo: NovaNotificationRepository,
        private val historyRepo: NotificationHistoryRepository,
        private val preferences: NotificationPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotificationCenterViewModel(context, notificationRepo, historyRepo, preferences) as T
        }
    }
}
