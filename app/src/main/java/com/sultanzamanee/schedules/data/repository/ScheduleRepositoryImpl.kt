package com.sultanzamanee.schedules.data.repository

import com.sultanzamanee.schedules.data.local.ScheduleDao
import com.sultanzamanee.schedules.data.local.ScheduleEntity
import com.sultanzamanee.schedules.data.mapper.toDomain
import com.sultanzamanee.schedules.data.mapper.toEntity
import com.sultanzamanee.schedules.domain.model.Schedule
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import com.sultanzamanee.schedules.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScheduleRepositoryImpl(private val dao: ScheduleDao) : ScheduleRepository {

    override fun observeSchedules(): Flow<List<Schedule>> =
        dao.observeSchedules().map { list -> list.map { it.toDomain() } }

    override suspend fun createSchedule(name: String): Long =
        dao.insertSchedule(ScheduleEntity(name = name.trim(), createdAt = System.currentTimeMillis()))

    override suspend fun renameSchedule(id: Long, name: String) = dao.renameSchedule(id, name.trim())

    override suspend fun deleteSchedule(id: Long) = dao.deleteSchedule(id)

    override suspend fun getScheduleName(id: Long): String? = dao.getScheduleName(id)

    override fun observeEvents(scheduleId: Long): Flow<List<ScheduleEvent>> =
        dao.observeEvents(scheduleId).map { list -> list.map { it.toDomain() } }

    override suspend fun getEvent(id: Long): ScheduleEvent? = dao.getEvent(id)?.toDomain()

    override suspend fun getEventsOfSchedule(scheduleId: Long): List<ScheduleEvent> =
        dao.getEventsOfSchedule(scheduleId).map { it.toDomain() }

    override suspend fun getAllEventsWithReminders(): List<ScheduleEvent> =
        dao.getAllEventsWithReminders().map { it.toDomain() }

    override suspend fun saveEvent(event: ScheduleEvent): Long =
        if (event.id == 0L) {
            dao.insertEvent(event.toEntity())
        } else {
            dao.updateEvent(event.toEntity())
            event.id
        }

    override suspend fun deleteEvent(id: Long) = dao.deleteEvent(id)
}
