package com.novanex.novaui.integration

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import com.novanex.novaui.domain.models.LauncherOverlay

/**
 * Coordinates mutually exclusive opening, closing, and transitions between
 * NOVA Notification Center and NOVA Glass Control Center.
 */
object NovaPanelNavigation {

    fun canOpenNotificationCenter(currentOverlay: LauncherOverlay): Boolean {
        return currentOverlay !is LauncherOverlay.NotificationCenter
    }

    fun canOpenControlCenter(currentOverlay: LauncherOverlay): Boolean {
        return currentOverlay !is LauncherOverlay.ControlPanel
    }

    fun topPanelEnter(durationMs: Int): EnterTransition =
        slideInVertically(
            animationSpec = tween(durationMillis = durationMs),
            initialOffsetY = { -it }
        ) + fadeIn(animationSpec = tween(durationMillis = (durationMs * 0.85f).toInt().coerceAtLeast(120)))

    fun topPanelExit(durationMs: Int): ExitTransition =
        slideOutVertically(
            animationSpec = tween(durationMillis = durationMs),
            targetOffsetY = { -it }
        ) + fadeOut(animationSpec = tween(durationMillis = (durationMs * 0.8f).toInt().coerceAtLeast(100)))
}
