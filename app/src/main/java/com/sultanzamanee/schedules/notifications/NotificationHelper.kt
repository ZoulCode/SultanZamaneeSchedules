package com.sultanzamanee.schedules.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sultanzamanee.schedules.MainActivity
import com.sultanzamanee.schedules.R
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import com.sultanzamanee.schedules.util.formatAsTime
import java.time.DayOfWeek
import java.util.Locale

object NotificationHelper {
    const val CHANNEL_ID = "schedule_reminders"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = context.getString(R.string.channel_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // guarded by areNotificationsEnabled()
    fun showReminder(context: Context, event: ScheduleEvent, scheduleName: String?, day: DayOfWeek) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val time = event.startMinutes.formatAsTime(Locale.getDefault())
        val text = if (event.reminderMinutes == 0) {
            context.getString(R.string.notif_starting_now, time)
        } else {
            context.getString(R.string.notif_starts_in, event.reminderMinutes, time)
        }
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(event.title)
            .setContentText(text)
            .setSubText(scheduleName)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()
        manager.notify(AlarmScheduler.requestCode(event.id, day.value), notification)
    }
}
