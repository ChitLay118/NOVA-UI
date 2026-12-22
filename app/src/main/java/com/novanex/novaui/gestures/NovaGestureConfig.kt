package com.novanex.novaui.gestures

import com.novanex.novaui.domain.models.StatusBarConfig
import kotlin.math.roundToInt

/**
 * Derived thresholds and timing values for the split status bar swipe system.
 */
data class NovaGestureConfig(
    val enableLeftSwipe: Boolean = true,
    val enableRightSwipe: Boolean = true,
    val minSwipeDistanceDp: Float = 44f,
    val sensitivity: Float = 1.0f,
    val animationSpeed: Float = 1.0f
) {
    /**
     * Higher sensitivity lowers the required downward drag distance proportionally.
     */
    val effectiveSwipeDistanceDp: Float
        get() = (minSwipeDistanceDp / sensitivity.coerceIn(0.5f, 1.8f)).coerceIn(18f, 120f)

    /**
     * Downward velocity (dp/s) that qualifies a quick flick as a valid swipe.
     */
    val effectiveVelocityThresholdDpPerSec: Float
        get() = (360f / sensitivity.coerceIn(0.5f, 1.8f)).coerceIn(180f, 650f)

    /**
     * Animation duration in milliseconds scaled by configured speed.
     */
    val panelAnimationDurationMs: Int
        get() = (280f / animationSpeed.coerceIn(0.5f, 1.8f)).roundToInt().coerceIn(140, 560)

    companion object {
        fun fromStatusBarConfig(config: StatusBarConfig): NovaGestureConfig = NovaGestureConfig(
            enableLeftSwipe = config.enableLeftSwipeNotification,
            enableRightSwipe = config.enableRightSwipeControlCenter,
            minSwipeDistanceDp = config.swipeDistanceDp,
            sensitivity = config.gestureSensitivity,
            animationSpeed = config.gestureAnimationSpeed
        )
    }
}
