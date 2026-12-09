package com.sultanzamanee.schedules.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sultanzamanee.schedules.domain.model.EventCategory

@Composable
fun EventCategory.accentColor(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        EventCategory.LECTURE -> if (dark) Color(0xFF8AB4F8) else Color(0xFF1A5FB4)
        EventCategory.TUTORIAL -> if (dark) Color(0xFFFFB74D) else Color(0xFFB45309)
        EventCategory.LAB -> if (dark) Color(0xFF81C995) else Color(0xFF1E7B3A)
        EventCategory.GENERAL -> if (dark) Color(0xFFD7A8F5) else Color(0xFF7B3FA0)
        EventCategory.NONE -> MaterialTheme.colorScheme.primary
    }
}
