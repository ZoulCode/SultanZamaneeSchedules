package com.sultanzamanee.schedules.domain.logic

import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import com.sultanzamanee.schedules.util.toLocalTime
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

object ReminderTimeCalculator {

    /** Epoch millis of the next notification for [event] on [day], strictly after [now]. */
    fun nextTriggerMillis(
        event: ScheduleEvent,
        day: DayOfWeek,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Long {
        var date: LocalDate = now.toLocalDate().with(TemporalAdjusters.nextOrSame(day))
        var trigger = triggerFor(date, event, now)
        while (!trigger.isAfter(now)) {
            date = date.plusWeeks(1)
            trigger = triggerFor(date, event, now)
        }
        return trigger.toInstant().toEpochMilli()
    }

    private fun triggerFor(date: LocalDate, event: ScheduleEvent, now: ZonedDateTime): ZonedDateTime =
        date.atTime(event.startMinutes.toLocalTime())
            .atZone(now.zone)
            .minusMinutes(event.reminderMinutes.toLong())
}
