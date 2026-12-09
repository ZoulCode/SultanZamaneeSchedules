package com.sultanzamanee.schedules.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sultanzamanee.schedules.SchedulesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L)
        val dayValue = intent.getIntExtra(EXTRA_DAY, -1)
        if (eventId < 0 || dayValue !in 1..7) return

        val container = (context.applicationContext as SchedulesApp).container
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val day = DayOfWeek.of(dayValue)
                val event = container.repository.getEvent(eventId)
                if (event != null && event.hasReminder && event.occursOn(day)) {
                    val scheduleName = container.repository.getScheduleName(event.scheduleId)
                    NotificationHelper.showReminder(context.applicationContext, event, scheduleName, day)
                    container.reminderScheduler.scheduleDay(event, day) // re-arm for next week
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMINDER = "com.sultanzamanee.schedules.ACTION_REMINDER"
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_DAY = "day"
    }
}
