package com.smartautomation.eventmanager.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartautomation.eventmanager.data.local.entity.EventPackEntity
import com.smartautomation.eventmanager.data.local.entity.PackEntity
import com.smartautomation.eventmanager.data.local.entity.ProfileEntity
import com.smartautomation.eventmanager.data.local.entity.ScheduleEntity
import com.smartautomation.eventmanager.data.local.entity.SessionStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PackDao {
    @Query("SELECT * FROM packs ORDER BY name")
    fun observeAll(): Flow<List<PackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pack: PackEntity): Long

    @Update
    suspend fun update(pack: PackEntity)

    @Delete
    suspend fun delete(pack: PackEntity)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY name")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getById(id: Long): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ProfileEntity): Long

    @Update
    suspend fun update(profile: ProfileEntity)

    @Delete
    suspend fun delete(profile: ProfileEntity)
}

@Dao
interface EventPackDao {
    @Query("SELECT * FROM event_packs ORDER BY name")
    fun observeAll(): Flow<List<EventPackEntity>>

    @Query("SELECT * FROM event_packs WHERE id = :id")
    suspend fun getById(id: Long): EventPackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pack: EventPackEntity): Long

    @Update
    suspend fun update(pack: EventPackEntity)

    @Delete
    suspend fun delete(pack: EventPackEntity)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY hourOfDay, minuteOfDay")
    fun observeAll(): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: ScheduleEntity): Long

    @Update
    suspend fun update(schedule: ScheduleEntity)

    @Delete
    suspend fun delete(schedule: ScheduleEntity)
}

@Dao
interface SessionStateDao {
    @Query("SELECT * FROM session_state WHERE id = 1")
    fun observe(): Flow<SessionStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: SessionStateEntity)
}
