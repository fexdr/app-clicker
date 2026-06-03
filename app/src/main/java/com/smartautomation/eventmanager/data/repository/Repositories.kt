package com.smartautomation.eventmanager.data.repository

import com.smartautomation.eventmanager.data.local.JsonCodec.toDomain
import com.smartautomation.eventmanager.data.local.JsonCodec.toEntity
import com.smartautomation.eventmanager.data.local.dao.EventPackDao
import com.smartautomation.eventmanager.data.local.dao.PackDao
import com.smartautomation.eventmanager.data.local.dao.ProfileDao
import com.smartautomation.eventmanager.data.local.dao.ScheduleDao
import com.smartautomation.eventmanager.data.local.dao.SessionStateDao
import com.smartautomation.eventmanager.data.local.entity.PackEntity
import com.smartautomation.eventmanager.data.local.entity.ScheduleEntity
import com.smartautomation.eventmanager.data.local.entity.SessionStateEntity
import com.smartautomation.eventmanager.domain.model.EventPack
import com.smartautomation.eventmanager.domain.model.Pack
import com.smartautomation.eventmanager.domain.model.Profile
import com.smartautomation.eventmanager.domain.model.RunningSession
import com.smartautomation.eventmanager.domain.model.ScheduleEntry
import com.smartautomation.eventmanager.domain.model.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PackRepository @Inject constructor(private val packDao: PackDao) {
    fun observePacks(): Flow<List<Pack>> = packDao.observeAll().map { list ->
        list.map { Pack(it.id, it.name, it.description) }
    }

    suspend fun save(pack: Pack): Long {
        val entity = PackEntity(pack.id, pack.name, pack.description)
        return if (pack.id == 0L) packDao.insert(entity) else {
            packDao.update(entity); pack.id
        }
    }

    suspend fun delete(pack: Pack) = packDao.delete(PackEntity(pack.id, pack.name, pack.description))
}

@Singleton
class ProfileRepository @Inject constructor(private val profileDao: ProfileDao) {
    fun observeProfiles(): Flow<List<Profile>> =
        profileDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): Profile? = profileDao.getById(id)?.toDomain()

    suspend fun save(profile: Profile): Long {
        val entity = profile.toEntity()
        return if (profile.id == 0L) profileDao.insert(entity) else {
            profileDao.update(entity); profile.id
        }
    }

    suspend fun delete(profile: Profile) = profileDao.delete(profile.toEntity())
}

@Singleton
class EventPackRepository @Inject constructor(private val eventPackDao: EventPackDao) {
    fun observeEventPacks(): Flow<List<EventPack>> =
        eventPackDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): EventPack? = eventPackDao.getById(id)?.toDomain()

    suspend fun save(pack: EventPack): Long {
        val entity = pack.toEntity()
        return if (pack.id == 0L) eventPackDao.insert(entity) else {
            eventPackDao.update(entity); pack.id
        }
    }

    suspend fun delete(pack: EventPack) = eventPackDao.delete(pack.toEntity())
}

@Singleton
class ScheduleRepository @Inject constructor(private val scheduleDao: ScheduleDao) {
    fun observeSchedules(): Flow<List<ScheduleEntry>> =
        scheduleDao.observeAll().map { list ->
            list.map {
                ScheduleEntry(
                    id = it.id,
                    name = it.name,
                    profileId = it.profileId,
                    eventPackId = it.eventPackId,
                    hourOfDay = it.hourOfDay,
                    minuteOfDay = it.minuteOfDay,
                    enabled = it.enabled,
                    delayMs = it.delayMs
                )
            }
        }

    suspend fun save(entry: ScheduleEntry): Long {
        val entity = ScheduleEntity(
            id = entry.id,
            name = entry.name,
            profileId = entry.profileId,
            eventPackId = entry.eventPackId,
            hourOfDay = entry.hourOfDay,
            minuteOfDay = entry.minuteOfDay,
            enabled = entry.enabled,
            delayMs = entry.delayMs
        )
        return if (entry.id == 0L) scheduleDao.insert(entity) else {
            scheduleDao.update(entity); entry.id
        }
    }

    suspend fun delete(entry: ScheduleEntry) {
        scheduleDao.delete(
            ScheduleEntity(
                entry.id, entry.name, entry.profileId, entry.eventPackId,
                entry.hourOfDay, entry.minuteOfDay, entry.enabled, entry.delayMs
            )
        )
    }
}

@Singleton
class SessionRepository @Inject constructor(private val sessionStateDao: SessionStateDao) {
    fun observeSession(): Flow<RunningSession> =
        sessionStateDao.observe().map { entity ->
            if (entity == null) RunningSession()
            else RunningSession(
                profileName = entity.profileName,
                eventPackName = entity.eventPackName,
                state = when {
                    entity.isPaused -> SessionState.PAUSED
                    entity.isRunning -> SessionState.RUNNING
                    else -> SessionState.IDLE
                },
                elapsedMs = entity.elapsedMs,
                currentStepIndex = entity.stepIndex,
                statusMessage = entity.statusMessage
            )
        }

    suspend fun persist(session: RunningSession, profileId: Long?, eventPackId: Long?) {
        sessionStateDao.upsert(
            SessionStateEntity(
                isRunning = session.state == SessionState.RUNNING,
                isPaused = session.state == SessionState.PAUSED,
                profileId = profileId,
                eventPackId = eventPackId,
                profileName = session.profileName,
                eventPackName = session.eventPackName,
                elapsedMs = session.elapsedMs,
                stepIndex = session.currentStepIndex,
                statusMessage = session.statusMessage
            )
        )
    }
}
