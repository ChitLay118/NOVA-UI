package com.novanex.novaui

import android.app.Application
import com.novanex.novaui.controlcenter.NovaControlRepository
import com.novanex.novaui.data.database.NovaDatabase
import com.novanex.novaui.data.datastore.SettingsDataStore
import com.novanex.novaui.data.repositories.LauncherRepository
import com.novanex.novaui.notification.data.NotificationHistoryRepository
import com.novanex.novaui.notification.data.NovaNotificationRepository
import com.novanex.novaui.notification.database.NotificationHistoryDatabase
import com.novanex.novaui.notification.preferences.NotificationPreferences
import com.novanex.novaui.services.AppDiscoveryService
import com.novanex.novaui.services.DeviceTelemetryService
import com.novanex.novaui.statusbar.NovaSystemStatusRepository
import com.novanex.novaui.widgets.androidwidgets.NovaAppWidgetManager

class LauncherApplication : Application() {

    lateinit var database: NovaDatabase
        private set

    lateinit var settingsDataStore: SettingsDataStore
        private set

    lateinit var repository: LauncherRepository
        private set

    lateinit var appDiscoveryService: AppDiscoveryService
        private set

    lateinit var telemetryService: DeviceTelemetryService
        private set

    lateinit var widgetManager: NovaAppWidgetManager
        private set

    lateinit var notificationHistoryDatabase: NotificationHistoryDatabase
        private set

    lateinit var notificationPreferences: NotificationPreferences
        private set

    lateinit var notificationRepository: NovaNotificationRepository
        private set

    lateinit var notificationHistoryRepository: NotificationHistoryRepository
        private set

    lateinit var systemStatusRepository: NovaSystemStatusRepository
        private set

    lateinit var controlRepository: NovaControlRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = NovaDatabase.getInstance(this)
        settingsDataStore = SettingsDataStore(this)
        repository = LauncherRepository(database.novaDao(), settingsDataStore)
        appDiscoveryService = AppDiscoveryService(this)
        telemetryService = DeviceTelemetryService(this)
        widgetManager = NovaAppWidgetManager(this)

        notificationHistoryDatabase = NotificationHistoryDatabase.getInstance(this)
        notificationPreferences = NotificationPreferences(this)
        notificationRepository = NovaNotificationRepository()
        notificationHistoryRepository = NotificationHistoryRepository(
            notificationHistoryDatabase.historyDao()
        )

        systemStatusRepository = NovaSystemStatusRepository(this)
        controlRepository = NovaControlRepository(this)
    }
}
