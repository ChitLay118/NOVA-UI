package com.novanex.novaui.widgets.androidwidgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable

data class AvailableWidgetProvider(
    val providerPackage: String,
    val providerClass: String,
    val label: String,
    val minWidthDp: Int,
    val minHeightDp: Int,
    val info: AppWidgetProviderInfo
)

class NovaAppWidgetManager(private val context: Context) {

    companion object {
        const val APP_WIDGET_HOST_ID = 1042
    }

    val appWidgetManager: AppWidgetManager? = runCatching { AppWidgetManager.getInstance(context) }.getOrNull()
    val appWidgetHost: AppWidgetHost? = runCatching { AppWidgetHost(context, APP_WIDGET_HOST_ID) }.getOrNull()

    fun startListening() {
        runCatching { appWidgetHost?.startListening() }
    }

    fun stopListening() {
        runCatching { appWidgetHost?.stopListening() }
    }

    fun allocateAppWidgetId(): Int = runCatching { appWidgetHost?.allocateAppWidgetId() ?: -1 }.getOrDefault(-1)

    fun deleteAppWidgetId(appWidgetId: Int) {
        if (appWidgetId >= 0) {
            runCatching { appWidgetHost?.deleteAppWidgetId(appWidgetId) }
        }
    }

    fun getInstalledProviders(): List<AvailableWidgetProvider> {
        val manager = appWidgetManager ?: return emptyList()
        val pm = context.packageManager
        return runCatching {
            manager.installedProviders.map { info ->
                val label = runCatching { info.loadLabel(pm)?.toString() }.getOrNull()
                    ?.takeIf { it.isNotBlank() } ?: info.provider.className.substringAfterLast('.')
                AvailableWidgetProvider(
                    providerPackage = info.provider.packageName,
                    providerClass = info.provider.className,
                    label = label,
                    minWidthDp = info.minWidth,
                    minHeightDp = info.minHeight,
                    info = info
                )
            }.sortedBy { it.label.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun tryBindWidget(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean {
        val manager = appWidgetManager ?: return false
        if (appWidgetId < 0) return false
        return runCatching {
            manager.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)
        }.getOrDefault(false)
    }

    fun createBindIntent(appWidgetId: Int, info: AppWidgetProviderInfo): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
        }

    fun createHostView(appWidgetId: Int): AppWidgetHostView? {
        val manager = appWidgetManager ?: return null
        val host = appWidgetHost ?: return null
        if (appWidgetId < 0) return null
        val info = runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()
            ?: return null
        return runCatching {
            host.createView(context, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
            }
        }.getOrNull()
    }

    fun loadPreviewDrawable(info: AppWidgetProviderInfo): Drawable? =
        runCatching { info.loadPreviewImage(context, 0) ?: info.loadIcon(context, 0) }.getOrNull()
}
