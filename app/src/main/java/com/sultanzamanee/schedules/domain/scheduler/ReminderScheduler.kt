package com.sultanzamanee.schedules.domain.scheduler

import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import java.time.DayOfWeek

/** Abstraction over the OS alarm facility so the domain layer stays Android-free. */
interface ReminderScheduler {
    /** Cancels any existing alarms for the event, then schedules new ones if reminders are on. */
    fun schedule(event: ScheduleEvent)

    /** Schedules the next occurrence for one weekday only (used to re-arm after an alarm fires). */
    fun scheduleDay(event: ScheduleEvent, day: DayOfWeek)

    fun cancel(eventId: Long)

    fun rescheduleAll(events: List<ScheduleEvent>)
}
