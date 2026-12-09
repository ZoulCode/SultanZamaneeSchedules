package com.sultanzamanee.schedules.domain.repository

import com.sultanzamanee.schedules.domain.model.Schedule
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun observeSchedules(): Flow<List<Schedule>>
    suspend fun createSchedule(name: String): Long
    suspend fun renameSchedule(id: Long, name: String)
    suspend fun deleteSchedule(id: Long)
    suspend fun getScheduleName(id: Long): String?

    fun observeEvents(scheduleId: Long): Flow<List<ScheduleEvent>>
    suspend fun getEvent(id: Long): ScheduleEvent?
    suspend fun getEventsOfSchedule(scheduleId: Long): List<ScheduleEvent>
    suspend fun getAllEventsWithReminders(): List<ScheduleEvent>
    suspend fun saveEvent(event: ScheduleEvent): Long
    suspend fun deleteEvent(id: Long)
}
