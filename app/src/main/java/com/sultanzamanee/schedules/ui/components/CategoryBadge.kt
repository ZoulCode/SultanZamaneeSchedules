package com.sultanzamanee.schedules.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sultanzamanee.schedules.domain.model.EventCategory
import com.sultanzamanee.schedules.ui.theme.accentColor

@Composable
fun CategoryBadge(category: EventCategory, modifier: Modifier = Modifier) {
    if (category == EventCategory.NONE) return
    val accent = category.accentColor()
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = stringResource(category.labelRes()),
            color = accent,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
