package com.smartautomation.eventmanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packs")
data class PackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = ""
)

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val packId: Long? = null,
    val actionsJson: String,
    val repeatCount: Int = 1,
    val loopEnabled: Boolean = false,
    val loopMaxIterations: Int = 0,
    val loopDelayMs: Long = 1000L
)

@Entity(tableName = "event_packs")
data class EventPackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val packId: Long? = null,
    val stepsJson: String,
    val loopForever: Boolean = false
)

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val profileId: Long? = null,
    val eventPackId: Long? = null,
    val hourOfDay: Int = 0,
    val minuteOfDay: Int = 0,
    val enabled: Boolean = true,
    val delayMs: Long = 0L
)

@Entity(tableName = "session_state")
data class SessionStateEntity(
    @PrimaryKey val id: Int = 1,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val profileId: Long? = null,
    val eventPackId: Long? = null,
    val profileName: String? = null,
    val eventPackName: String? = null,
    val elapsedMs: Long = 0L,
    val stepIndex: Int = 0,
    val statusMessage: String = ""
)
