package com.novanex.novaui.gestures

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Scoped split swipe-down detector for NOVA UI's own custom status bar area.
 *
 * - Touch starting in the left half drags down to open Notification Center.
 * - Touch starting in the right half drags down to open Glass Control Center.
 * - Horizontal drags, taps, and cancelled gestures are ignored so home paging,
 *   double tap, long press, and Android system edge gestures are unaffected.
 */
fun Modifier.novaSplitStatusBarGesture(
    config: NovaGestureConfig,
    onLeftSwipeDown: () -> Unit,
    onRightSwipeDown: () -> Unit
): Modifier = pointerInput(
    config.enableLeftSwipe,
    config.enableRightSwipe,
    config.minSwipeDistanceDp,
    config.sensitivity
) {
    val touchSlop = viewConfiguration.touchSlop
    val minDistancePx = config.effectiveSwipeDistanceDp.dp.toPx()
    val minVelocityPx = config.effectiveVelocityThresholdDpPerSec.dp.toPx()

    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val startedOnLeft = down.position.x < (size.width / 2f)
        if (startedOnLeft && !config.enableLeftSwipe) return@awaitEachGesture
        if (!startedOnLeft && !config.enableRightSwipe) return@awaitEachGesture

        val tracker = VelocityTracker()
        tracker.addPosition(down.uptimeMillis, down.position)

        var totalDx = 0f
        var totalDy = 0f
        var decidedVertical = false
        var triggered = false

        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                val vy = tracker.calculateVelocity().y
                if (!triggered && decidedVertical && (totalDy >= minDistancePx || (totalDy > minDistancePx * 0.45f && vy >= minVelocityPx))) {
                    triggered = true
                    if (startedOnLeft) onLeftSwipeDown() else onRightSwipeDown()
                }
                break
            }

            tracker.addPosition(change.uptimeMillis, change.position)
            val delta = change.positionChange()
            totalDx += delta.x
            totalDy += delta.y

            if (!decidedVertical) {
                if (abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                    // Horizontal gesture — yield immediately
                    break
                }
                if (totalDy > touchSlop && totalDy > abs(totalDx) * 1.2f) {
                    decidedVertical = true
                    change.consume()
                } else if (totalDy < -touchSlop) {
                    break
                }
            } else {
                change.consume()
                if (!triggered && totalDy >= minDistancePx) {
                    triggered = true
                    if (startedOnLeft) onLeftSwipeDown() else onRightSwipeDown()
                    break
                }
            }
        }
    }
}

/**
 * Detects a deliberate swipe-up to close a panel, or swipe-down to expand a panel.
 */
fun Modifier.novaPanelVerticalGestures(
    config: NovaGestureConfig,
    onSwipeUpClose: () -> Unit,
    onSwipeDownExpand: (() -> Unit)? = null
): Modifier = pointerInput(config.minSwipeDistanceDp, config.sensitivity, onSwipeDownExpand != null) {
    val touchSlop = viewConfiguration.touchSlop
    val minDistancePx = (config.effectiveSwipeDistanceDp * 1.05f).dp.toPx()
    val minVelocityPx = config.effectiveVelocityThresholdDpPerSec.dp.toPx()

    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val tracker = VelocityTracker()
        tracker.addPosition(down.uptimeMillis, down.position)

        var totalDx = 0f
        var totalDy = 0f
        var decidedVertical = false

        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                if (decidedVertical) {
                    val vy = tracker.calculateVelocity().y
                    if (totalDy <= -minDistancePx || (totalDy < -touchSlop * 2f && vy <= -minVelocityPx)) {
                        onSwipeUpClose()
                    } else if (onSwipeDownExpand != null &&
                        (totalDy >= minDistancePx || (totalDy > touchSlop * 2f && vy >= minVelocityPx))
                    ) {
                        onSwipeDownExpand()
                    }
                }
                break
            }
            tracker.addPosition(change.uptimeMillis, change.position)
            val delta = change.positionChange()
            totalDx += delta.x
            totalDy += delta.y

            if (!decidedVertical) {
                if (abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                    break
                }
                if (abs(totalDy) > touchSlop && abs(totalDy) > abs(totalDx) * 1.25f) {
                    decidedVertical = true
                    change.consume()
                }
            } else {
                change.consume()
            }
        }
    }
}
