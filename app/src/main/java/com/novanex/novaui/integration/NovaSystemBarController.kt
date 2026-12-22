package com.novanex.novaui.integration

import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Safely manages the original Android status bar visibility strictly inside
 * NOVA UI's own Activity window using WindowInsetsControllerCompat.
 */
class NovaSystemBarController {

    fun applyLauncherBarPolicy(
        activity: Activity,
        hideSystemStatusBar: Boolean,
        isDarkTheme: Boolean
    ) {
        runCatching {
            val window = activity.window ?: return
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.isAppearanceLightStatusBars = !isDarkTheme
            controller.isAppearanceLightNavigationBars = !isDarkTheme
            if (hideSystemStatusBar) {
                controller.hide(WindowInsetsCompat.Type.statusBars())
            } else {
                controller.show(WindowInsetsCompat.Type.statusBars())
            }
        }
    }

    fun restoreSystemBars(activity: Activity, isDarkTheme: Boolean) {
        runCatching {
            val window = activity.window ?: return
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !isDarkTheme
            controller.isAppearanceLightNavigationBars = !isDarkTheme
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }
}
