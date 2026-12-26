package com.hkm.glassui.theme

import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/**
 * Calibrated single-pulse haptic feedback controller (Tonser preference).
 * Uses API-safe fallbacks so crisp tactile pulses fire reliably across Android 7â€“16
 * and custom OEM skins (OneUI, HyperOS, ColorOS) while honoring the user's toggle.
 */
class AppHaptics(
    private val view: View,
    private val enabled: Boolean
) {
    private var lastPulseMs = 0L

    private fun perform(constant: Int, minIntervalMs: Long = 32L) {
        if (!enabled) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastPulseMs < minIntervalMs) return
        lastPulseMs = now
        view.performHapticFeedback(constant)
    }

    fun click() = perform(HapticFeedbackConstants.VIRTUAL_KEY, minIntervalMs = 30L)

    fun tick() = perform(HapticFeedbackConstants.CLOCK_TICK, minIntervalMs = 24L)

    /**
     * Ultra-crisp Taptic-style detent pulse fired strictly while scrubbing/scrolling
     * across card boundaries in horizontal shelves (Apple Watch Crown feel).
     * Rate-limited so fast flings stay refined and never buzzy.
     */
    fun scrollDetent() {
        val code = if (Build.VERSION.SDK_INT >= 34) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code, minIntervalMs = 54L)
    }

    /**
     * Slightly richer discrete snap pulse when a hero carousel card or pager page locks in.
     */
    fun pageSnap() {
        val code = if (Build.VERSION.SDK_INT >= 34) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            HapticFeedbackConstants.TEXT_HANDLE_MOVE
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code, minIntervalMs = 70L)
    }

    fun boundaryBump() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.GESTURE_END
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code, minIntervalMs = 120L)
    }

    fun selection() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            HapticFeedbackConstants.TEXT_HANDLE_MOVE
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code, minIntervalMs = 26L)
    }

    fun impact() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            HapticFeedbackConstants.CONTEXT_CLICK
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        perform(code, minIntervalMs = 45L)
    }

    fun success() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        perform(code, minIntervalMs = 55L)
    }

    fun warning() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        perform(code, minIntervalMs = 55L)
    }

    fun toggle(active: Boolean) {
        if (active) impact() else tick()
    }
}

@Composable
fun rememberAppHaptics(enabled: Boolean): AppHaptics {
    val view = LocalView.current
    return remember(view, enabled) { AppHaptics(view, enabled) }
}

val LocalAppHaptics = staticCompositionLocalOf<AppHaptics> {
    error("LocalAppHaptics must be provided inside GlassUiTheme")
}
