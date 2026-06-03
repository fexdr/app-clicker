package com.smartautomation.eventmanager.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ActionType {
    TAP, SWIPE, DELAY
}

@Serializable
data class AutomationAction(
    val type: ActionType,
    val x: Float = 0f,
    val y: Float = 0f,
    val endX: Float = 0f,
    val endY: Float = 0f,
    val durationMs: Long = 300L,
    val delayAfterMs: Long = 0L
)

@Serializable
data class LoopSettings(
    val enabled: Boolean = false,
    val maxIterations: Int = 0,
    val delayBetweenLoopsMs: Long = 1000L
)

@Serializable
data class Profile(
    val id: Long = 0,
    val name: String,
    val packId: Long? = null,
    val actions: List<AutomationAction> = emptyList(),
    val repeatCount: Int = 1,
    val loopSettings: LoopSettings = LoopSettings()
)

@Serializable
data class Pack(
    val id: Long = 0,
    val name: String,
    val description: String = ""
)

@Serializable
enum class WorkflowStepType {
    RUN_PROFILE,
    DELAY,
    LAUNCH_APP,
    RESTART_APP,
    CLOSE_POPUPS,
    LOOP_FOREVER
}

@Serializable
data class WorkflowStep(
    val type: WorkflowStepType,
    val profileId: Long? = null,
    val delayMs: Long = 0L,
    val packageName: String? = null
)

@Serializable
data class EventPack(
    val id: Long = 0,
    val name: String,
    val packId: Long? = null,
    val steps: List<WorkflowStep> = emptyList(),
    val loopForever: Boolean = false
)

@Serializable
data class ScheduleEntry(
    val id: Long = 0,
    val name: String,
    val profileId: Long? = null,
    val eventPackId: Long? = null,
    val hourOfDay: Int = 0,
    val minuteOfDay: Int = 0,
    val enabled: Boolean = true,
    val delayMs: Long = 0L
)

enum class SessionState {
    IDLE, RUNNING, PAUSED, STOPPED
}

data class RunningSession(
    val profileName: String? = null,
    val eventPackName: String? = null,
    val state: SessionState = SessionState.IDLE,
    val elapsedMs: Long = 0L,
    val currentStepIndex: Int = 0,
    val statusMessage: String = ""
)
