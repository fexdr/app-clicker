package com.smartautomation.eventmanager.data.local

import com.smartautomation.eventmanager.domain.model.AutomationAction
import com.smartautomation.eventmanager.domain.model.EventPack
import com.smartautomation.eventmanager.domain.model.LoopSettings
import com.smartautomation.eventmanager.domain.model.Profile
import com.smartautomation.eventmanager.domain.model.WorkflowStep
import com.smartautomation.eventmanager.data.local.entity.EventPackEntity
import com.smartautomation.eventmanager.data.local.entity.ProfileEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object JsonCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun actionsToJson(actions: List<AutomationAction>): String =
        json.encodeToString(actions)

    fun actionsFromJson(raw: String): List<AutomationAction> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    fun stepsToJson(steps: List<WorkflowStep>): String =
        json.encodeToString(steps)

    fun stepsFromJson(raw: String): List<WorkflowStep> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    fun ProfileEntity.toDomain(): Profile = Profile(
        id = id,
        name = name,
        packId = packId,
        actions = actionsFromJson(actionsJson),
        repeatCount = repeatCount,
        loopSettings = LoopSettings(
            enabled = loopEnabled,
            maxIterations = loopMaxIterations,
            delayBetweenLoopsMs = loopDelayMs
        )
    )

    fun Profile.toEntity(): ProfileEntity = ProfileEntity(
        id = id,
        name = name,
        packId = packId,
        actionsJson = actionsToJson(actions),
        repeatCount = repeatCount,
        loopEnabled = loopSettings.enabled,
        loopMaxIterations = loopSettings.maxIterations,
        loopDelayMs = loopSettings.delayBetweenLoopsMs
    )

    fun EventPackEntity.toDomain(): EventPack = EventPack(
        id = id,
        name = name,
        packId = packId,
        steps = stepsFromJson(stepsJson),
        loopForever = loopForever
    )

    fun EventPack.toEntity(): EventPackEntity = EventPackEntity(
        id = id,
        name = name,
        packId = packId,
        stepsJson = stepsToJson(steps),
        loopForever = loopForever
    )
}
