@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.sultanzamanee.schedules.ui.screens.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sultanzamanee.schedules.R
import com.sultanzamanee.schedules.domain.model.EventCategory
import com.sultanzamanee.schedules.domain.model.ReminderOptions
import com.sultanzamanee.schedules.ui.components.ConfirmDialog
import com.sultanzamanee.schedules.ui.components.TimePickerDialog
import com.sultanzamanee.schedules.ui.components.currentLocale
import com.sultanzamanee.schedules.ui.components.labelRes
import com.sultanzamanee.schedules.ui.components.reminderLabel
import com.sultanzamanee.schedules.ui.viewmodel.AppViewModelProvider
import com.sultanzamanee.schedules.ui.viewmodel.EventEditorViewModel
import com.sultanzamanee.schedules.util.WeekDays
import com.sultanzamanee.schedules.util.formatAsTime
import com.sultanzamanee.schedules.util.localizedName

@Composable
fun EventEditorScreen(
    onClose: () -> Unit,
    viewModel: EventEditorViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val finished by viewModel.finished.collectAsStateWithLifecycle()
    val locale = currentLocale()
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(finished) { if (finished) onClose() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(if (viewModel.isEditing) R.string.edit_event else R.string.new_event)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Title
                OutlinedTextField(
                    value = state.title,
                    onValueChange = viewModel::setTitle,
                    label = { Text(stringResource(R.string.field_title)) },
                    singleLine = true,
                    isError = state.titleError,
                    supportingText = { if (state.titleError) Text(stringResource(R.string.error_title_required)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )

                // Days
                Section(stringResource(R.string.field_days)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.days.size == 7,
                            onClick = viewModel::toggleEveryDay,
                            label = { Text(stringResource(R.string.every_day)) }
                        )
                        WeekDays.ordered.forEach { day ->
                            FilterChip(
                                selected = day in state.days,
                                onClick = { viewModel.toggleDay(day) },
                                label = { Text(day.localizedName(locale)) }
                            )
                        }
                    }
                    if (state.daysError) ErrorText(stringResource(R.string.error_days_required))
                }

                // Times
                Section(null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TimeField(
                            label = stringResource(R.string.field_start),
                            value = state.startMinutes.formatAsTime(locale),
                            onClick = { pickStart = true },
                            modifier = Modifier.weight(1f)
                        )
                        TimeField(
                            label = stringResource(R.string.field_end),
                            value = state.endMinutes?.formatAsTime(locale),
                            onClick = { pickEnd = true },
                            onClear = { viewModel.setEnd(null) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (state.timeError) ErrorText(stringResource(R.string.error_end_before_start))
                }

                // Category
                Section(stringResource(R.string.field_category)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EventCategory.values().forEach { category ->
                            FilterChip(
                                selected = state.category == category,
                                onClick = { viewModel.setCategory(category) },
                                label = { Text(stringResource(category.labelRes())) }
                            )
                        }
                    }
                }

                // Reminder
                Section(stringResource(R.string.field_reminder)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReminderOptions.PRESETS.forEach { minutes ->
                            FilterChip(
                                selected = !state.customSelected && state.reminderMinutes == minutes,
                                onClick = { viewModel.selectReminderPreset(minutes) },
                                label = { Text(reminderLabel(minutes)) }
                            )
                        }
                        FilterChip(
                            selected = state.customSelected,
                            onClick = viewModel::selectCustomReminder,
                            label = { Text(stringResource(R.string.reminder_custom)) }
                        )
                    }
                    if (state.customSelected) {
                        OutlinedTextField(
                            value = state.customText,
                            onValueChange = viewModel::setCustomText,
                            label = { Text(stringResource(R.string.reminder_custom_hint)) },
                            singleLine = true,
                            isError = state.customError,
                            supportingText = { if (state.customError) Text(stringResource(R.string.error_custom_invalid)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Button(
                    onClick = viewModel::save,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) { Text(stringResource(R.string.save)) }
            }
        }
    }

    if (pickStart) {
        TimePickerDialog(
            initialMinutes = state.startMinutes,
            onConfirm = { viewModel.setStart(it); pickStart = false },
            onDismiss = { pickStart = false }
        )
    }
    if (pickEnd) {
        TimePickerDialog(
            initialMinutes = state.endMinutes ?: (state.startMinutes + 60).coerceAtMost(23 * 60 + 59),
            onConfirm = { viewModel.setEnd(it); pickEnd = false },
            onDismiss = { pickEnd = false }
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.delete_event_title),
            message = stringResource(R.string.delete_event_message, state.title),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = { confirmDelete = false; viewModel.delete() },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun Section(title: String?, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title != null) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        content()
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}

@Composable
private fun TimeField(
    label: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClear: (() -> Unit)? = null
) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = value ?: stringResource(R.string.not_set),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (value == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
            if (onClear != null && value != null) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear))
                }
            }
        }
    }
}
