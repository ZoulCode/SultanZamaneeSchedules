package com.sultanzamanee.schedules.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Tiny SharedPreferences wrapper: remembers which schedule is open. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _activeScheduleId = MutableStateFlow(prefs.getLong(KEY_ACTIVE, -1L))
    val activeScheduleId: StateFlow<Long> = _activeScheduleId.asStateFlow()

    fun setActiveScheduleId(id: Long) {
        prefs.edit().putLong(KEY_ACTIVE, id).apply()
        _activeScheduleId.value = id
    }

    private companion object {
        const val KEY_ACTIVE = "active_schedule_id"
    }
}
