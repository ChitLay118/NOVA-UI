package com.novanex.novaui.notification.data

import com.novanex.novaui.notification.database.NotificationHistoryDao
import com.novanex.novaui.notification.database.NotificationHistoryEntity
import com.novanex.novaui.notification.model.NotificationItem
import kotlinx.coroutines.flow.Flow

class NotificationHistoryRepository(private val dao: NotificationHistoryDao) {

    val history: Flow<List<NotificationHistoryEntity>> = dao.observeHistory()

    suspend fun recordIfEnabled(item: NotificationItem, historyEnabled: Boolean, hideSensitive: Boolean) {
        if (!historyEnabled || item.isGroupSummary) return
        val recentCutoff = item.timestamp - 30_000L
        dao.deleteRecentDuplicates(item.key, recentCutoff)
        val contentToSave = if (hideSensitive) null else item.compactBody
        dao.insert(
            NotificationHistoryEntity(
                notificationKey = item.key,
                packageName = item.packageName,
                appName = item.appName,
                title = if (hideSensitive) item.appName else item.title,
                content = contentToSave,
                receivedAtMs = item.timestamp,
                category = item.category
            )
        )
    }

    suspend fun deleteEntry(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
