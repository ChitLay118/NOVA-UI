package com.novanex.novaui

import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ControlTileSize
import com.novanex.novaui.domain.models.ControlTileType
import com.novanex.novaui.domain.models.GestureAction
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.GridPreset
import com.novanex.novaui.domain.models.HomeSettings
import com.novanex.novaui.domain.models.LauncherOverlay
import com.novanex.novaui.domain.models.NovaWallpapers
import com.novanex.novaui.domain.models.StatusBarConfig
import com.novanex.novaui.gestures.NovaGestureConfig
import com.novanex.novaui.integration.NovaPanelNavigation
import com.novanex.novaui.notification.model.NotificationPrefs
import com.novanex.novaui.notification.model.NotificationStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NovaUiUnitTest {

    @Test
    fun `grid presets match expected dimensions`() {
        assertEquals(4, GridPreset.G4X5.cols)
        assertEquals(5, GridPreset.G4X5.rows)
        assertEquals(4, GridPreset.G4X6.cols)
        assertEquals(6, GridPreset.G4X6.rows)
        assertEquals(5, GridPreset.G5X5.cols)
        assertEquals(5, GridPreset.G5X5.rows)
        assertEquals(5, GridPreset.G5X6.cols)
        assertEquals(6, GridPreset.G5X6.rows)
    }

    @Test
    fun `built in wallpaper gallery resolves valid fallback`() {
        val fallback = NovaWallpapers.byId("unknown_id")
        assertTrue(fallback.colors.isNotEmpty())
        assertEquals("nova_obsidian_aurora", fallback.id)
    }

    @Test
    fun `default glass config and home settings use valid bounds`() {
        val glass = GlassConfig()
        assertEquals(AppearanceMode.DARK_AMOLED_GLASS, glass.appearanceMode)
        assertTrue(glass.glassTransparency in 0.25f..0.95f)
        assertTrue(glass.cornerRadiusDp in 12f..36f)

        val home = HomeSettings()
        assertTrue(home.dockCount in 3..5)
        assertTrue(home.pageCount in 1..6)
    }

    @Test
    fun `notification preferences default to privacy first local state`() {
        val prefs = NotificationPrefs()
        assertTrue(prefs.centerEnabled)
        assertFalse(prefs.historyEnabled)
        assertTrue(prefs.groupNotifications)
        assertTrue(prefs.confirmClearAll)
        assertTrue(prefs.hideOnLockedDevice)
        assertEquals(NotificationStyle.GLASS, prefs.style)
        assertTrue(GestureAction.entries.contains(GestureAction.OPEN_NOTIFICATION_CENTER))
    }

    @Test
    fun `status bar config defaults and gesture scaling stay in safe bounds`() {
        val sb = StatusBarConfig()
        assertTrue(sb.enabled)
        assertTrue(sb.enableLeftSwipeNotification)
        assertTrue(sb.enableRightSwipeControlCenter)
        assertEquals(ControlTileSize.MEDIUM, sb.controlCenterTileSize)
        assertEquals(ControlTileType.entries.size, sb.visibleControlTiles.size)
        assertEquals(ControlTileType.defaultOrder, sb.tileOrder)

        val sensitive = NovaGestureConfig.fromStatusBarConfig(sb.copy(gestureSensitivity = 1.6f, gestureAnimationSpeed = 1.4f))
        val relaxed = NovaGestureConfig.fromStatusBarConfig(sb.copy(gestureSensitivity = 0.6f, gestureAnimationSpeed = 0.7f))
        assertTrue(sensitive.effectiveSwipeDistanceDp < relaxed.effectiveSwipeDistanceDp)
        assertTrue(sensitive.panelAnimationDurationMs < relaxed.panelAnimationDurationMs)
    }

    @Test
    fun `panel navigation enforces mutually exclusive open checks`() {
        assertTrue(NovaPanelNavigation.canOpenNotificationCenter(LauncherOverlay.None))
        assertTrue(NovaPanelNavigation.canOpenControlCenter(LauncherOverlay.None))
        assertFalse(NovaPanelNavigation.canOpenNotificationCenter(LauncherOverlay.NotificationCenter))
        assertTrue(NovaPanelNavigation.canOpenControlCenter(LauncherOverlay.NotificationCenter))
        assertFalse(NovaPanelNavigation.canOpenControlCenter(LauncherOverlay.ControlPanel))
        assertTrue(NovaPanelNavigation.canOpenNotificationCenter(LauncherOverlay.ControlPanel))
    }
}
