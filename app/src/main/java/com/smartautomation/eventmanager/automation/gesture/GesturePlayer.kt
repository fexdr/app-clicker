package com.smartautomation.eventmanager.automation.gesture

import com.smartautomation.eventmanager.domain.model.AutomationAction
import com.smartautomation.eventmanager.domain.model.Profile
import kotlinx.coroutines.delay

/**
 * Plays back gesture/action sequences via AccessibilityService.
 */
interface GesturePlayer {
    suspend fun playProfile(profile: Profile, onProgress: suspend (Int, Int) -> Unit = { _, _ -> })
    fun cancel()
    val isPlaying: Boolean
}

class AccessibilityGesturePlayer(
    private val executor: GestureExecutor
) : GesturePlayer {
    @Volatile
    private var playing = false

    override val isPlaying: Boolean get() = playing

    override suspend fun playProfile(profile: Profile, onProgress: suspend (Int, Int) -> Unit) {
        playing = true
        try {
            val repeats = profile.repeatCount.coerceAtLeast(1)
            var iteration = 0
            do {
                profile.actions.forEachIndexed { index, action ->
                    onProgress(index + 1, profile.actions.size)
                    executor.execute(action)
                    if (action.delayAfterMs > 0) {
                        delay(action.delayAfterMs)
                    }
                }
                iteration++
                if (profile.loopSettings.enabled && profile.loopSettings.maxIterations > 0 &&
                    iteration >= profile.loopSettings.maxIterations
                ) break
                if (profile.loopSettings.enabled && iteration > 0) {
                    delay(profile.loopSettings.delayBetweenLoopsMs)
                }
            } while (profile.loopSettings.enabled && playing)
        } finally {
            playing = false
        }
    }

    override fun cancel() {
        playing = false
    }
}

interface GestureExecutor {
    suspend fun execute(action: AutomationAction)
}
