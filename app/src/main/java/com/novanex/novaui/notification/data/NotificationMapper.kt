package com.novanex.novaui.notification.data

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.service.notification.StatusBarNotification
import com.novanex.novaui.notification.model.NotificationAction
import com.novanex.novaui.notification.model.NotificationItem

data class LiveNotificationRef(
    val contentIntent: PendingIntent?,
    val actions: List<Notification.Action>
)

object NotificationMapper {

    fun map(context: Context, sbn: StatusBarNotification): Pair<NotificationItem, LiveNotificationRef> {
        val notification = sbn.notification
        val extras = notification?.extras
        val pkg = sbn.packageName.orEmpty()
        val appName = resolveAppName(context, pkg)

        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: extras?.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val subText = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()

        val flags = notification?.flags ?: 0
        val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
            (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
        val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0

        val rawActions = notification?.actions?.toList().orEmpty()
        val mappedActions = rawActions.mapIndexedNotNull { idx, action ->
            val actionTitle = action.title?.toString()?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            val remoteInputs = action.remoteInputs
            val firstRemote = remoteInputs?.firstOrNull()
            NotificationAction(
                title = actionTitle,
                actionIndex = idx,
                supportsRemoteInput = firstRemote != null,
                remoteInputLabel = firstRemote?.label?.toString()
            )
        }

        val item = NotificationItem(
            key = sbn.key,
            packageName = pkg,
            appName = appName,
            title = title,
            text = text,
            subText = subText,
            bigText = bigText,
            timestamp = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis(),
            isOngoing = isOngoing,
            isClearable = sbn.isClearable,
            isGroupSummary = isGroupSummary,
            groupKey = sbn.groupKey,
            category = notification?.category,
            channelId = notification?.channelId,
            hasContentIntent = notification?.contentIntent != null,
            actions = mappedActions,
            isExpanded = false
        )

        val liveRef = LiveNotificationRef(
            contentIntent = notification?.contentIntent,
            actions = rawActions
        )
        return item to liveRef
    }

    private fun resolveAppName(context: Context, packageName: String): String {
        if (packageName.isBlank()) return "App"
        val pm = context.packageManager
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(info).toString().takeIf { it.isNotBlank() } ?: packageName
        }.getOrDefault(packageName)
    }
}
