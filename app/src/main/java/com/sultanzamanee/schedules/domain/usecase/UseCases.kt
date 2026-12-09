package com.sultanzamanee.schedules.domain.usecase

import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import com.sultanzamanee.schedules.domain.repository.ScheduleRepository
import com.sultanzamanee.schedules.domain.scheduler.ReminderScheduler

class SaveEventUseCase(
    private val repository: ScheduleRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(event: ScheduleEvent): Long {
        val id = repository.saveEvent(event)
        scheduler.schedule(event.copy(id = id))
        return id
    }
}

class DeleteEventUseCase(
    private val repository: ScheduleRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(eventId: Long) {
        scheduler.cancel(eventId)
        repository.deleteEvent(eventId)
    }
}

class DeleteScheduleUseCase(
    private val repository: ScheduleRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(scheduleId: Long) {
        repository.getEventsOfSchedule(scheduleId).forEach { scheduler.cancel(it.id) }
        repository.deleteSchedule(scheduleId)
    }
}

class RescheduleAllRemindersUseCase(
    private val repository: ScheduleRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke() {
        scheduler.rescheduleAll(repository.getAllEventsWithReminders())
    }
}
