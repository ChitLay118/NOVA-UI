package com.novanex.novaui.notification.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NotificationHistoryEntity::class], version = 1, exportSchema = false)
abstract class NotificationHistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): NotificationHistoryDao

    companion object {
        @Volatile
        private var instance: NotificationHistoryDatabase? = null

        fun getInstance(context: Context): NotificationHistoryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NotificationHistoryDatabase::class.java,
                    "nova_notification_history.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
