package com.sultanzamanee.schedules.util

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

object WeekDays {
    /** Saturday-first week, as used by the day tabs. */
    val ordered: List<DayOfWeek> = listOf(
        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    )
}

fun Int.toLocalTime(): LocalTime = LocalTime.of((this / 60).coerceIn(0, 23), (this % 60).coerceIn(0, 59))

fun Int.formatAsTime(locale: Locale): String =
    toLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))

fun DayOfWeek.localizedName(locale: Locale, style: TextStyle = TextStyle.FULL): String =
    getDisplayName(style, locale)
