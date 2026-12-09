package com.sultanzamanee.schedules

import android.content.Context
import com.sultanzamanee.schedules.data.local.AppDatabase
import com.sultanzamanee.schedules.data.local.SettingsStore
import com.sultanzamanee.schedules.data.repository.ScheduleRepositoryImpl
import com.sultanzamanee.schedules.domain.repository.ScheduleRepository
import com.sultanzamanee.schedules.domain.scheduler.ReminderScheduler
import com.sultanzamanee.schedules.domain.usecase.DeleteEventUseCase
import com.sultanzamanee.schedules.domain.usecase.DeleteScheduleUseCase
import com.sultanzamanee.schedules.domain.usecase.RescheduleAllRemindersUseCase
import com.sultanzamanee.schedules.domain.usecase.SaveEventUseCase
import com.sultanzamanee.schedules.notifications.AlarmScheduler

/** Lightweight manual dependency container (no DI framework = smaller APK, faster start). */
class AppContainer(private val appContext: Context) {
    private val database by lazy { AppDatabase.getInstance(appContext) }

    val repository: ScheduleRepository by lazy { ScheduleRepositoryImpl(database.scheduleDao()) }
    val reminderScheduler: ReminderScheduler by lazy { AlarmScheduler(appContext) }
    val settings: SettingsStore by lazy { SettingsStore(appContext) }

    val saveEventUseCase by lazy { SaveEventUseCase(repository, reminderScheduler) }
    val deleteEventUseCase by lazy { DeleteEventUseCase(repository, reminderScheduler) }
    val deleteScheduleUseCase by lazy { DeleteScheduleUseCase(repository, reminderScheduler) }
    val rescheduleAllRemindersUseCase by lazy { RescheduleAllRemindersUseCase(repository, reminderScheduler) }
}
