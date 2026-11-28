package com.venice.ffaim

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class AimAccessibilityService : AccessibilityService() {

    private var busy = false
    private var holding = false
    private val last = Path()
    private var lastX = 0f
    private var lastY = 0f

    override fun onServiceConnected() {
        instance = this
    }

    fun begin(x: Float, y: Float) {
        if (busy || holding) return
        lastX = x; lastY = y
        val p = Path().apply { moveTo(x, y); lineTo(x + 0.1f, y + 0.1f) }
        last.set(p)
        busy = true
        dispatch(GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(p, 0, 1, true)).build()) {
            holding = true; busy = false
        }
    }

    fun moveTo(x: Float, y: Float) {
        if (busy || !holding) return
        val p = Path().apply { moveTo(lastX, lastY); lineTo(x, y) }
        last.set(p)
        busy = true
        val b = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(p, 0, 1, true))
        dispatch(b.build()) { busy = false }
        lastX = x; lastY = y
    }

    fun end() {
        if (busy || !holding) return
        holding = false
        val p = Path().apply { moveTo(lastX, lastY); lineTo(lastX + 0.1f, lastY + 0.1f) }
        busy = true
        dispatch(GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(p, 0, 1, false)).build()) {
            busy = false
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    companion object {
        @Volatile var instance: AimAccessibilityService? = null
    }
}
