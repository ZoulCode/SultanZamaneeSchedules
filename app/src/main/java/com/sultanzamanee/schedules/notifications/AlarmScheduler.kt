package com.sultanzamanee.schedules.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.sultanzamanee.schedules.domain.logic.ReminderTimeCalculator
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import com.sultanzamanee.schedules.domain.scheduler.ReminderScheduler
import com.sultanzamanee.schedules.util.PermissionUtils
import java.time.DayOfWeek

/**
 * One alarm per (event, weekday). Each alarm re-arms itself for the following week when it fires,
 * so nothing runs in the background between reminders.
 */
class AlarmScheduler(private val context: Context) : ReminderScheduler {

    private val alarmManager: AlarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(event: ScheduleEvent) {
        cancel(event.id)
        if (!event.hasReminder) return
        event.days.forEach { scheduleDay(event, it) }
    }

    override fun scheduleDay(event: ScheduleEvent, day: DayOfWeek) {
        if (!event.hasReminder) return
        val triggerAt = ReminderTimeCalculator.nextTriggerMillis(event, day)
        val pending = buildPendingIntent(event.id, day.value, create = true) ?: return
        try {
            if (PermissionUtils.canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    override fun cancel(eventId: Long) {
        for (day in 1..7) {
            buildPendingIntent(eventId, day, create = false)?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
    }

    override fun rescheduleAll(events: List<ScheduleEvent>) {
        events.forEach { schedule(it) }
    }

    private fun buildPendingIntent(eventId: Long, dayValue: Int, create: Boolean): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMINDER
            putExtra(ReminderReceiver.EXTRA_EVENT_ID, eventId)
            putExtra(ReminderReceiver.EXTRA_DAY, dayValue)
        }
        val flags = PendingIntent.FLAG_IMMUTABLE or
            if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE
        return PendingIntent.getBroadcast(context, requestCode(eventId, dayValue), intent, flags)
    }

    companion object {
        fun requestCode(eventId: Long, dayValue: Int): Int = (eventId * 8 + dayValue).toInt()
    }
}
