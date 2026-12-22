package com.novanex.novaui.notification.service

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.novanex.novaui.LauncherApplication
import com.novanex.novaui.notification.data.NotificationMapper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NovaNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val appOrNull: LauncherApplication?
        get() = application as? LauncherApplication

    override fun onListenerConnected() {
        super.onListenerConnected()
        val app = appOrNull ?: return
        app.notificationRepository.setAccessState(true)
        app.notificationRepository.attachListenerCallbacks(
            onCancel = { key ->
                runCatching { cancelNotification(key) }
            },
            onClearAll = {
                runCatching {
                    val active = activeNotifications ?: return@runCatching
                    active.filter { it.isClearable }.forEach { sbn ->
                        runCatching { cancelNotification(sbn.key) }
                    }
                }
            }
        )
        syncActiveNotifications()
    }

    override fun onListenerDisconnected() {
        appOrNull?.notificationRepository?.detachListenerCallbacks()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotif = sbn ?: return
        val app = appOrNull ?: return
        val (item, liveRef) = NotificationMapper.map(applicationContext, statusBarNotif)
        app.notificationRepository.upsert(item, liveRef)

        serviceScope.launch {
            runCatching {
                val prefs = app.notificationPreferences.getSnapshot()
                if (prefs.historyEnabled && statusBarNotif.packageName !in prefs.hiddenPackages) {
                    app.notificationHistoryRepository.recordIfEnabled(
                        item = item,
                        historyEnabled = true,
                        hideSensitive = prefs.hideSensitiveContent
                    )
                }
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val key = sbn?.key ?: return
        appOrNull?.notificationRepository?.remove(key)
    }

    override fun onDestroy() {
        appOrNull?.notificationRepository?.detachListenerCallbacks()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun syncActiveNotifications() {
        val app = appOrNull ?: return
        serviceScope.launch {
            runCatching {
                val current = activeNotifications ?: return@launch
                val mapped = current.map { NotificationMapper.map(applicationContext, it) }
                app.notificationRepository.replaceAll(mapped)
            }
        }
    }

    companion object {
        fun isNotificationAccessGranted(context: Context): Boolean {
            return runCatching {
                NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
            }.getOrDefault(false)
        }

        fun openNotificationAccessSettings(context: Context) {
            runCatching {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                runCatching {
                    val fb = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fb)
                }
            }
        }

        fun openAppNotificationSettings(context: Context, packageName: String) {
            runCatching {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                runCatching {
                    val fb = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.fromParts("package", packageName, null)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fb)
                }
            }
        }
    }
}
