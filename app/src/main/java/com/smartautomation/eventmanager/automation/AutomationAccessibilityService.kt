package com.smartautomation.eventmanager.automation

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import com.smartautomation.eventmanager.automation.gesture.GestureExecutor
import com.smartautomation.eventmanager.domain.model.ActionType
import com.smartautomation.eventmanager.domain.model.AutomationAction
import com.smartautomation.eventmanager.game.PopupDetector
import com.smartautomation.eventmanager.game.PopupDetectorImpl
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AutomationAccessibilityService : AccessibilityService(), GestureExecutor {

    private val popupDetector: PopupDetector = PopupDetectorImpl()

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Window events feed popup detection extension point
        if (event != null) popupDetector.onWindowEvent(rootInActiveWindow)
    }

    override fun onInterrupt() = Unit

    override suspend fun execute(action: AutomationAction) {
        when (action.type) {
            ActionType.TAP -> dispatchTap(action.x, action.y, action.durationMs)
            ActionType.SWIPE -> dispatchSwipe(
                action.x, action.y, action.endX, action.endY, action.durationMs
            )
            ActionType.DELAY -> kotlinx.coroutines.delay(action.durationMs)
        }
    }

    private suspend fun dispatchTap(x: Float, y: Float, durationMs: Long) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceAtLeast(50))
        dispatchGestureAwait(GestureDescription.Builder().addStroke(stroke).build())
    }

    private suspend fun dispatchSwipe(
        x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long
    ) {
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceAtLeast(100))
        dispatchGestureAwait(GestureDescription.Builder().addStroke(stroke).build())
    }

    private suspend fun dispatchGestureAwait(gesture: GestureDescription) {
        suspendCancellableCoroutine { cont ->
            val ok = dispatchGesture(gesture, null, null)
            if (!ok) cont.resume(Unit) else cont.resume(Unit)
        }
    }

    fun scanPopups() = popupDetector.findDismissTargets(rootInActiveWindow)

    companion object {
        @Volatile
        var instance: AutomationAccessibilityService? = null
    }
}
