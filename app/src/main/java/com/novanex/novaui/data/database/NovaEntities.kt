package com.novanex.novaui.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "home_shortcuts")
data class ShortcutEntity(
    @PrimaryKey val id: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val pageIndex: Int,
    val position: Int
)

@Entity(tableName = "home_folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pageIndex: Int,
    val position: Int
)

@Entity(tableName = "folder_items", primaryKeys = ["folderId", "packageName", "activityName"])
data class FolderItemEntity(
    val folderId: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val sortOrder: Int
)

@Entity(tableName = "dock_items")
data class DockItemEntity(
    @PrimaryKey val position: Int,
    val packageName: String,
    val activityName: String,
    val label: String
)

@Entity(tableName = "placed_widgets")
data class WidgetEntity(
    @PrimaryKey val id: String,
    val pageIndex: Int,
    val orderIndex: Int,
    val isAndroidAppWidget: Boolean,
    val smartTypeName: String?,
    val appWidgetId: Int,
    val providerPackage: String?,
    val providerClass: String?,
    val label: String,
    val colSpan: Int,
    val rowSpan: Int
)

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val packageName: String,
    val isHidden: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchMs: Long = 0L,
    val customLabel: String? = null
)
