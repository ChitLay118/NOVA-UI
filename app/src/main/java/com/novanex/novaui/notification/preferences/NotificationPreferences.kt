package com.novanex.novaui.notification.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.novanex.novaui.notification.model.NotificationPrefs
import com.novanex.novaui.notification.model.NotificationSortOrder
import com.novanex.novaui.notification.model.NotificationStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.novaNotificationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nova_notification_prefs"
)

class NotificationPreferences(private val context: Context) {

    private object Keys {
        val CENTER_ENABLED = booleanPreferencesKey("center_enabled")
        val SHOW_COUNT_BADGE = booleanPreferencesKey("show_count_badge")
        val GROUP_NOTIFICATIONS = booleanPreferencesKey("group_notifications")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHOW_APP_ICONS = booleanPreferencesKey("show_app_icons")
        val SHOW_APP_NAME = booleanPreferencesKey("show_app_name")
        val SHOW_TIMESTAMPS = booleanPreferencesKey("show_timestamps")
        val STYLE = stringPreferencesKey("style")
        val SHOW_CONTENT = booleanPreferencesKey("show_content")
        val HIDE_SENSITIVE = booleanPreferencesKey("hide_sensitive")
        val HIDE_ON_LOCKED = booleanPreferencesKey("hide_on_locked")
        val HISTORY_ENABLED = booleanPreferencesKey("history_enabled")
        val DEFAULT_EXPANDED = booleanPreferencesKey("default_expanded")
        val SWIPE_TO_DISMISS = booleanPreferencesKey("swipe_to_dismiss")
        val CONFIRM_CLEAR_ALL = booleanPreferencesKey("confirm_clear_all")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
    }

    val prefs: Flow<NotificationPrefs> = context.novaNotificationDataStore.data.map { p ->
        NotificationPrefs(
            centerEnabled = p[Keys.CENTER_ENABLED] ?: true,
            showCountBadge = p[Keys.SHOW_COUNT_BADGE] ?: true,
            groupNotifications = p[Keys.GROUP_NOTIFICATIONS] ?: true,
            sortOrder = enumSafe(p[Keys.SORT_ORDER], NotificationSortOrder.NEWEST_FIRST),
            showAppIcons = p[Keys.SHOW_APP_ICONS] ?: true,
            showAppName = p[Keys.SHOW_APP_NAME] ?: true,
            showTimestamps = p[Keys.SHOW_TIMESTAMPS] ?: true,
            style = enumSafe(p[Keys.STYLE], NotificationStyle.GLASS),
            showContent = p[Keys.SHOW_CONTENT] ?: true,
            hideSensitiveContent = p[Keys.HIDE_SENSITIVE] ?: false,
            hideOnLockedDevice = p[Keys.HIDE_ON_LOCKED] ?: true,
            historyEnabled = p[Keys.HISTORY_ENABLED] ?: false,
            defaultExpanded = p[Keys.DEFAULT_EXPANDED] ?: false,
            swipeToDismiss = p[Keys.SWIPE_TO_DISMISS] ?: true,
            confirmClearAll = p[Keys.CONFIRM_CLEAR_ALL] ?: true,
            hiddenPackages = p[Keys.HIDDEN_PACKAGES] ?: emptySet()
        )
    }

    suspend fun getSnapshot(): NotificationPrefs = prefs.first()

    suspend fun update(transform: (NotificationPrefs) -> NotificationPrefs) {
        val next = transform(getSnapshot())
        context.novaNotificationDataStore.edit { p ->
            p[Keys.CENTER_ENABLED] = next.centerEnabled
            p[Keys.SHOW_COUNT_BADGE] = next.showCountBadge
            p[Keys.GROUP_NOTIFICATIONS] = next.groupNotifications
            p[Keys.SORT_ORDER] = next.sortOrder.name
            p[Keys.SHOW_APP_ICONS] = next.showAppIcons
            p[Keys.SHOW_APP_NAME] = next.showAppName
            p[Keys.SHOW_TIMESTAMPS] = next.showTimestamps
            p[Keys.STYLE] = next.style.name
            p[Keys.SHOW_CONTENT] = next.showContent
            p[Keys.HIDE_SENSITIVE] = next.hideSensitiveContent
            p[Keys.HIDE_ON_LOCKED] = next.hideOnLockedDevice
            p[Keys.HISTORY_ENABLED] = next.historyEnabled
            p[Keys.DEFAULT_EXPANDED] = next.defaultExpanded
            p[Keys.SWIPE_TO_DISMISS] = next.swipeToDismiss
            p[Keys.CONFIRM_CLEAR_ALL] = next.confirmClearAll
            p[Keys.HIDDEN_PACKAGES] = next.hiddenPackages
        }
    }

    private inline fun <reified T : Enum<T>> enumSafe(raw: String?, fallback: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
}
