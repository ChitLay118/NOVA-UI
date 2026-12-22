package com.novanex.novaui.notification.data

import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.novanex.novaui.notification.model.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

class NovaNotificationRepository {

    private val activeMap = ConcurrentHashMap<String, NotificationItem>()
    private val liveRefMap = ConcurrentHashMap<String, LiveNotificationRef>()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    private val _hasAccess = MutableStateFlow(false)
    val hasAccess: StateFlow<Boolean> = _hasAccess.asStateFlow()

    private var cancelCallback: ((String) -> Unit)? = null
    private var clearAllCallback: (() -> Unit)? = null

    fun setAccessState(granted: Boolean) {
        _hasAccess.value = granted
        if (!granted) {
            _isListenerConnected.value = false
        }
    }

    fun attachListenerCallbacks(
        onCancel: (String) -> Unit,
        onClearAll: () -> Unit
    ) {
        cancelCallback = onCancel
        clearAllCallback = onClearAll
        _isListenerConnected.value = true
    }

    fun detachListenerCallbacks() {
        cancelCallback = null
        clearAllCallback = null
        _isListenerConnected.value = false
    }

    fun replaceAll(entries: List<Pair<NotificationItem, LiveNotificationRef>>) {
        activeMap.clear()
        liveRefMap.clear()
        entries.forEach { (item, ref) ->
            // Skip duplicate empty group summaries if children exist
            activeMap[item.key] = item
            liveRefMap[item.key] = ref
        }
        publishFiltered()
    }

    fun upsert(item: NotificationItem, ref: LiveNotificationRef) {
        activeMap[item.key] = item
        liveRefMap[item.key] = ref
        publishFiltered()
    }

    fun remove(key: String) {
        activeMap.remove(key)
        liveRefMap.remove(key)
        publishFiltered()
    }

    fun dismiss(key: String) {
        val item = activeMap[key] ?: return
        if (!item.isClearable) return
        val cb = cancelCallback
        if (cb != null) {
            runCatching { cb(key) }
        } else {
            remove(key)
        }
    }

    fun clearAllClearable() {
        val cb = clearAllCallback
        if (cb != null) {
            runCatching { cb() }
        }
    }

    fun openNotification(key: String): Boolean {
        val ref = liveRefMap[key] ?: return false
        val pi = ref.contentIntent ?: return false
        return runCatching {
            pi.send()
            true
        }.getOrDefault(false)
    }

    fun executeAction(key: String, actionIndex: Int): Boolean {
        val ref = liveRefMap[key] ?: return false
        val action = ref.actions.getOrNull(actionIndex) ?: return false
        val pi = action.actionIntent ?: return false
        return runCatching {
            pi.send()
            true
        }.getOrDefault(false)
    }

    fun sendRemoteReply(context: Context, key: String, actionIndex: Int, replyText: String): Boolean {
        if (replyText.isBlank()) return false
        val ref = liveRefMap[key] ?: return false
        val action = ref.actions.getOrNull(actionIndex) ?: return false
        val remoteInputs = action.remoteInputs ?: return false
        val pi = action.actionIntent ?: return false
        return runCatching {
            val fillIntent = Intent()
            val bundle = Bundle()
            remoteInputs.forEach { ri ->
                bundle.putCharSequence(ri.resultKey, replyText.trim())
            }
            RemoteInput.addResultsToIntent(remoteInputs, fillIntent, bundle)
            pi.send(context, 0, fillIntent)
            true
        }.getOrDefault(false)
    }

    private fun publishFiltered() {
        val all = activeMap.values.toList()
        // Hide group summary rows when real child notifications share the same groupKey
        val childGroupKeys = all
            .filter { !it.isGroupSummary && !it.groupKey.isNullOrBlank() }
            .mapNotNull { it.groupKey }
            .toSet()

        val filtered = all
            .filter { item ->
                !(item.isGroupSummary && !item.groupKey.isNullOrBlank() && item.groupKey in childGroupKeys)
            }
            .sortedByDescending { it.timestamp }
        _notifications.value = filtered
    }
}
