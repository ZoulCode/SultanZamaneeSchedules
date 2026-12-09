package com.sultanzamanee.schedules.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sultanzamanee.schedules.R
import com.sultanzamanee.schedules.domain.model.EventCategory
import com.sultanzamanee.schedules.domain.model.ReminderOptions

@StringRes
fun EventCategory.labelRes(): Int = when (this) {
    EventCategory.NONE -> R.string.category_none
    EventCategory.LECTURE -> R.string.category_lecture
    EventCategory.TUTORIAL -> R.string.category_tutorial
    EventCategory.LAB -> R.string.category_lab
    EventCategory.GENERAL -> R.string.category_general
}

@Composable
fun reminderLabel(minutes: Int): String = when {
    minutes == ReminderOptions.OFF -> stringResource(R.string.reminder_off)
    minutes == 0 -> stringResource(R.string.reminder_at_time)
    else -> stringResource(R.string.reminder_before, minutes)
}
