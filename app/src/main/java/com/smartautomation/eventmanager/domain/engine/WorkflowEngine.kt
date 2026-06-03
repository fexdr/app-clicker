package com.smartautomation.eventmanager.domain.engine

import com.smartautomation.eventmanager.automation.gesture.AccessibilityGesturePlayer
import com.smartautomation.eventmanager.automation.gesture.GesturePlayer
import com.smartautomation.eventmanager.automation.AutomationAccessibilityService
import com.smartautomation.eventmanager.data.repository.EventPackRepository
import com.smartautomation.eventmanager.data.repository.ProfileRepository
import com.smartautomation.eventmanager.data.repository.SessionRepository
import com.smartautomation.eventmanager.domain.model.EventPack
import com.smartautomation.eventmanager.domain.model.RunningSession
import com.smartautomation.eventmanager.domain.model.SessionState
import com.smartautomation.eventmanager.domain.model.WorkflowStepType
import com.smartautomation.eventmanager.game.GameManager
import com.smartautomation.eventmanager.game.PopupCloser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkflowEngine @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val eventPackRepository: EventPackRepository,
    private val sessionRepository: SessionRepository,
    private val gameManager: GameManager,
    private val popupCloser: PopupCloser
) {
    private val _session = MutableStateFlow(RunningSession())
    val session: StateFlow<RunningSession> = _session.asStateFlow()

    private var job: Job? = null
    @Volatile
    private var paused = false

    private fun gesturePlayer(): GesturePlayer? {
        val service = AutomationAccessibilityService.instance ?: return null
        return AccessibilityGesturePlayer(service)
    }

    fun startEventPack(scope: CoroutineScope, packId: Long) {
        stop()
        job = scope.launch {
            val pack = eventPackRepository.getById(packId) ?: return@launch
            runPack(pack)
        }
    }

    fun startProfile(scope: CoroutineScope, profileId: Long) {
        stop()
        job = scope.launch {
            val profile = profileRepository.getById(profileId) ?: return@launch
            updateSession(
                RunningSession(
                    profileName = profile.name,
                    state = SessionState.RUNNING,
                    statusMessage = "Playing profile"
                ),
                profileId = profile.id
            )
            gesturePlayer()?.playProfile(profile) { current, total ->
                updateSession(
                    _session.value.copy(
                        statusMessage = "Action $current/$total",
                        elapsedMs = _session.value.elapsedMs + 50
                    ),
                    profileId = profile.id
                )
            }
            updateSession(_session.value.copy(state = SessionState.IDLE), profileId = profile.id)
        }
    }

    private suspend fun runPack(pack: EventPack) {
        var stepIndex = 0
        updateSession(
            RunningSession(
                eventPackName = pack.name,
                state = SessionState.RUNNING,
                statusMessage = "Starting workflow"
            ),
            eventPackId = pack.id
        )
        try {
            do {
                if (!isLoopActive()) return
                while (paused) delay(200)
                val step = pack.steps.getOrNull(stepIndex) ?: break
                updateSession(
                    _session.value.copy(
                        currentStepIndex = stepIndex,
                        statusMessage = "Step: ${step.type}"
                    ),
                    eventPackId = pack.id
                )
                when (step.type) {
                    WorkflowStepType.RUN_PROFILE -> {
                        val profile = step.profileId?.let { profileRepository.getById(it) }
                        if (profile != null) gesturePlayer()?.playProfile(profile)
                    }
                    WorkflowStepType.DELAY -> delay(step.delayMs)
                    WorkflowStepType.LAUNCH_APP -> step.packageName?.let { gameManager.launchApp(it) }
                    WorkflowStepType.RESTART_APP -> step.packageName?.let { gameManager.restartApp(it) }
                    WorkflowStepType.CLOSE_POPUPS -> popupCloser.closePopups()
                    WorkflowStepType.LOOP_FOREVER -> { /* flag handled below */ }
                }
                stepIndex++
                if (stepIndex >= pack.steps.size) {
                    if (pack.loopForever || pack.steps.any { it.type == WorkflowStepType.LOOP_FOREVER }) {
                        stepIndex = 0
                    } else break
                }
            } while (isLoopActive())
        } catch (_: CancellationException) {
            updateSession(_session.value.copy(state = SessionState.STOPPED), eventPackId = pack.id)
        } finally {
            if (_session.value.state == SessionState.RUNNING) {
                updateSession(_session.value.copy(state = SessionState.IDLE), eventPackId = pack.id)
            }
        }
    }

    fun pause() {
        paused = true
        _session.value = _session.value.copy(state = SessionState.PAUSED)
    }

    fun resume() {
        paused = false
        _session.value = _session.value.copy(state = SessionState.RUNNING)
    }

    fun stop() {
        job?.cancel()
        job = null
        paused = false
        gesturePlayer()?.cancel()
        _session.value = RunningSession(state = SessionState.STOPPED)
    }

    private fun isLoopActive(): Boolean = job?.isActive == true

    private suspend fun updateSession(
        session: RunningSession,
        profileId: Long? = null,
        eventPackId: Long? = null
    ) {
        _session.value = session
        sessionRepository.persist(session, profileId, eventPackId)
    }
}
