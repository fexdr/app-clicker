package com.smartautomation.eventmanager.scheduler

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.smartautomation.eventmanager.data.repository.ScheduleRepository
import com.smartautomation.eventmanager.domain.engine.WorkflowEngine
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutomationScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scheduleRepository: ScheduleRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun scheduleDelayedProfile(profileId: Long, delayMs: Long) {
        val request = OneTimeWorkRequestBuilder<AutomationWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_PROFILE_ID to profileId))
            .addTag(TAG_DELAYED)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "delayed_profile_$profileId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun scheduleDelayedEventPack(eventPackId: Long, delayMs: Long) {
        val request = OneTimeWorkRequestBuilder<AutomationWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_EVENT_PACK_ID to eventPackId))
            .addTag(TAG_DELAYED)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "delayed_pack_$eventPackId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun refreshDailySchedules() {
        scope.launch {
            val entries = scheduleRepository.observeSchedules().first()
            entries.filter { it.enabled }.forEach { entry ->
                val delay = millisUntil(entry.hourOfDay, entry.minuteOfDay) + entry.delayMs
                if (delay > 0) {
                    entry.profileId?.let { scheduleDelayedProfile(it, delay) }
                    entry.eventPackId?.let { scheduleDelayedEventPack(it, delay) }
                }
            }
        }
    }

    private fun millisUntil(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }

    companion object {
        const val KEY_PROFILE_ID = "profile_id"
        const val KEY_EVENT_PACK_ID = "event_pack_id"
        const val TAG_DELAYED = "delayed_automation"
    }
}

@HiltWorker
class AutomationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val workflowEngine: WorkflowEngine
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val profileId = inputData.getLong(AutomationScheduler.KEY_PROFILE_ID, -1L)
        val packId = inputData.getLong(AutomationScheduler.KEY_EVENT_PACK_ID, -1L)
        val scope = CoroutineScope(coroutineContext)
        return try {
            when {
                profileId > 0 -> workflowEngine.startProfile(scope, profileId)
                packId > 0 -> workflowEngine.startEventPack(scope, packId)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
