package com.sultanzamanee.schedules.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY createdAt ASC")
    fun observeSchedules(): Flow<List<ScheduleEntity>>

    @Insert
    suspend fun insertSchedule(entity: ScheduleEntity): Long

    @Query("UPDATE schedules SET name = :name WHERE id = :id")
    suspend fun renameSchedule(id: Long, name: String)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteSchedule(id: Long)

    @Query("SELECT name FROM schedules WHERE id = :id")
    suspend fun getScheduleName(id: Long): String?

    @Query("SELECT * FROM events WHERE scheduleId = :scheduleId ORDER BY startMinutes ASC")
    fun observeEvents(scheduleId: Long): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getEvent(id: Long): EventEntity?

    @Query("SELECT * FROM events WHERE scheduleId = :scheduleId")
    suspend fun getEventsOfSchedule(scheduleId: Long): List<EventEntity>

    @Query("SELECT * FROM events WHERE reminderMinutes >= 0")
    suspend fun getAllEventsWithReminders(): List<EventEntity>

    @Insert
    suspend fun insertEvent(entity: EventEntity): Long

    @Update
    suspend fun updateEvent(entity: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEvent(id: Long)
}
