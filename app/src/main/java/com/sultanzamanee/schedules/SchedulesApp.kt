package com.sultanzamanee.schedules

import android.app.Application
import com.sultanzamanee.schedules.notifications.NotificationHelper

class SchedulesApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
    }
}
