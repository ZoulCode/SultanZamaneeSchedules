package com.sultanzamanee.schedules.domain.model

import java.time.DayOfWeek

data class Schedule(
    val id: Long = 0,
    val name: String
)

enum class EventCategory(val key: String) {
    NONE("NONE"),
    LECTURE("LECTURE"),
    TUTORIAL("TUTORIAL"),
    LAB("LAB"),
    GENERAL("GENERAL");

    companion object {
        fun fromKey(key: String?): EventCategory = values().firstOrNull { it.key == key } ?: NONE
    }
}

data class ScheduleEvent(
    val id: Long = 0,
    val scheduleId: Long,
    val title: String,
    /** Bit 0 = Monday ... bit 6 = Sunday (java.time.DayOfWeek.value - 1). 127 = every day. */
    val daysMask: Int,
    val startMinutes: Int,
    val endMinutes: Int? = null,
    val category: EventCategory = EventCategory.NONE,
    /** Minutes before start. [ReminderOptions.OFF] disables notifications. */
    val reminderMinutes: Int = 10
) {
    val days: Set<DayOfWeek> get() = DayMask.toDays(daysMask)
    val hasReminder: Boolean get() = reminderMinutes >= 0
    fun occursOn(day: DayOfWeek): Boolean = daysMask and (1 shl (day.value - 1)) != 0
}

object ReminderOptions {
    const val OFF = -1
    const val MAX_CUSTOM_MINUTES = 10_080
    val PRESETS: List<Int> = listOf(OFF, 0, 5, 10, 15, 20, 25, 30)
}

object DayMask {
    const val ALL = 127

    fun of(days: Collection<DayOfWeek>): Int =
        days.fold(0) { acc, d -> acc or (1 shl (d.value - 1)) }

    fun toDays(mask: Int): Set<DayOfWeek> =
        DayOfWeek.values().filter { mask and (1 shl (it.value - 1)) != 0 }.toSet()
}
