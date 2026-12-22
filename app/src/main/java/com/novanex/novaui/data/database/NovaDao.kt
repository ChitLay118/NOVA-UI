package com.novanex.novaui.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NovaDao {
    // Shortcuts
    @Query("SELECT * FROM home_shortcuts ORDER BY pageIndex ASC, position ASC")
    fun observeShortcuts(): Flow<List<ShortcutEntity>>

    @Query("SELECT * FROM home_shortcuts ORDER BY pageIndex ASC, position ASC")
    suspend fun getShortcutsSnapshot(): List<ShortcutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShortcut(entity: ShortcutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShortcuts(entities: List<ShortcutEntity>)

    @Query("DELETE FROM home_shortcuts WHERE id = :id")
    suspend fun deleteShortcut(id: String)

    @Query("DELETE FROM home_shortcuts WHERE packageName = :packageName")
    suspend fun deleteShortcutsForPackage(packageName: String)

    @Query("DELETE FROM home_shortcuts")
    suspend fun clearShortcuts()

    // Folders
    @Query("SELECT * FROM home_folders ORDER BY pageIndex ASC, position ASC")
    fun observeFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM home_folders ORDER BY pageIndex ASC, position ASC")
    suspend fun getFoldersSnapshot(): List<FolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(entity: FolderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolders(entities: List<FolderEntity>)

    @Query("UPDATE home_folders SET name = :name WHERE id = :folderId")
    suspend fun renameFolder(folderId: String, name: String)

    @Query("DELETE FROM home_folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: String)

    @Query("DELETE FROM home_folders")
    suspend fun clearFolders()

    // Folder items
    @Query("SELECT * FROM folder_items ORDER BY folderId ASC, sortOrder ASC")
    fun observeFolderItems(): Flow<List<FolderItemEntity>>

    @Query("SELECT * FROM folder_items ORDER BY folderId ASC, sortOrder ASC")
    suspend fun getFolderItemsSnapshot(): List<FolderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolderItem(entity: FolderItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolderItems(entities: List<FolderItemEntity>)

    @Query("DELETE FROM folder_items WHERE folderId = :folderId AND packageName = :packageName")
    suspend fun removeItemFromFolder(folderId: String, packageName: String)

    @Query("DELETE FROM folder_items WHERE folderId = :folderId")
    suspend fun clearItemsForFolder(folderId: String)

    @Query("DELETE FROM folder_items WHERE packageName = :packageName")
    suspend fun deleteFolderItemsForPackage(packageName: String)

    @Query("DELETE FROM folder_items")
    suspend fun clearAllFolderItems()

    // Dock
    @Query("SELECT * FROM dock_items ORDER BY position ASC")
    fun observeDockItems(): Flow<List<DockItemEntity>>

    @Query("SELECT * FROM dock_items ORDER BY position ASC")
    suspend fun getDockSnapshot(): List<DockItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDockItem(entity: DockItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDockItems(entities: List<DockItemEntity>)

    @Query("DELETE FROM dock_items WHERE position = :position")
    suspend fun deleteDockItem(position: Int)

    @Query("DELETE FROM dock_items WHERE packageName = :packageName")
    suspend fun deleteDockItemsForPackage(packageName: String)

    @Query("DELETE FROM dock_items")
    suspend fun clearDock()

    // Widgets
    @Query("SELECT * FROM placed_widgets ORDER BY pageIndex ASC, orderIndex ASC")
    fun observeWidgets(): Flow<List<WidgetEntity>>

    @Query("SELECT * FROM placed_widgets ORDER BY pageIndex ASC, orderIndex ASC")
    suspend fun getWidgetsSnapshot(): List<WidgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidget(entity: WidgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidgets(entities: List<WidgetEntity>)

    @Query("UPDATE placed_widgets SET colSpan = :colSpan, rowSpan = :rowSpan WHERE id = :id")
    suspend fun resizeWidget(id: String, colSpan: Int, rowSpan: Int)

    @Query("DELETE FROM placed_widgets WHERE id = :id")
    suspend fun deleteWidget(id: String)

    @Query("DELETE FROM placed_widgets")
    suspend fun clearWidgets()

    // App Meta
    @Query("SELECT * FROM app_meta")
    fun observeAppMeta(): Flow<List<AppMetaEntity>>

    @Query("SELECT * FROM app_meta")
    suspend fun getAppMetaSnapshot(): List<AppMetaEntity>

    @Query("SELECT * FROM app_meta WHERE packageName = :packageName")
    suspend fun getAppMeta(packageName: String): AppMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppMeta(entity: AppMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppMetaList(entities: List<AppMetaEntity>)

    @Query("DELETE FROM app_meta")
    suspend fun clearAppMeta()
}
