package com.novanex.novaui.notification.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_history")
data class NotificationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String?,
    val content: String?,
    val receivedAtMs: Long,
    val category: String?
)
