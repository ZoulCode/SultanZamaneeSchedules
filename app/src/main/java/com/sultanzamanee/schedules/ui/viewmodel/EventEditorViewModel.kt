package com.sultanzamanee.schedules.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sultanzamanee.schedules.AppContainer
import com.sultanzamanee.schedules.domain.model.DayMask
import com.sultanzamanee.schedules.domain.model.EventCategory
import com.sultanzamanee.schedules.domain.model.ReminderOptions
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek

data class EditorState(
    val title: String = "",
    val days: Set<DayOfWeek> = emptySet(),
    val startMinutes: Int = 9 * 60,
    val endMinutes: Int? = null,
    val category: EventCategory = EventCategory.NONE,
    val reminderMinutes: Int = 10,
    val customSelected: Boolean = false,
    val customText: String = "",
    val titleError: Boolean = false,
    val daysError: Boolean = false,
    val timeError: Boolean = false,
    val customError: Boolean = false
)

class EventEditorViewModel(container: AppContainer, handle: SavedStateHandle) : ViewModel() {
    private val repository = container.repository
    private val saveEventUseCase = container.saveEventUseCase
    private val deleteEventUseCase = container.deleteEventUseCase

    private val scheduleId: Long = handle.get<Long>("scheduleId") ?: -1L
    private val eventId: Long = handle.get<Long>("eventId") ?: -1L
    private val initialDay: Int = (handle.get<Int>("day") ?: 6).coerceIn(1, 7)

    val isEditing: Boolean = eventId >= 0

    private val _state = MutableStateFlow(EditorState(days = setOf(DayOfWeek.of(initialDay))))
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private val _finished = MutableStateFlow(false)
    val finished: StateFlow<Boolean> = _finished.asStateFlow()

    init {
        if (isEditing) {
            viewModelScope.launch {
                repository.getEvent(eventId)?.let { e ->
                    val custom = e.reminderMinutes >= 0 && e.reminderMinutes !in ReminderOptions.PRESETS
                    _state.value = EditorState(
                        title = e.title,
                        days = e.days,
                        startMinutes = e.startMinutes,
                        endMinutes = e.endMinutes,
                        category = e.category,
                        reminderMinutes = e.reminderMinutes,
                        customSelected = custom,
                        customText = if (custom) e.reminderMinutes.toString() else ""
                    )
                }
            }
        }
    }

    fun setTitle(value: String) = _state.update { it.copy(title = value, titleError = false) }

    fun toggleDay(day: DayOfWeek) = _state.update {
        val next = if (day in it.days) it.days - day else it.days + day
        it.copy(days = next, daysError = false)
    }

    fun toggleEveryDay() = _state.update {
        val all = it.days.size == 7
        it.copy(days = if (all) emptySet() else DayOfWeek.values().toSet(), daysError = false)
    }

    fun setStart(minutes: Int) = _state.update { it.copy(startMinutes = minutes, timeError = false) }
    fun setEnd(minutes: Int?) = _state.update { it.copy(endMinutes = minutes, timeError = false) }
    fun setCategory(category: EventCategory) = _state.update { it.copy(category = category) }

    fun selectReminderPreset(minutes: Int) = _state.update {
        it.copy(reminderMinutes = minutes, customSelected = false, customError = false)
    }

    fun selectCustomReminder() = _state.update { it.copy(customSelected = true) }

    fun setCustomText(text: String) = _state.update {
        it.copy(customText = text.filter(Char::isDigit).take(5), customError = false)
    }

    fun save() {
        val s = _state.value
        val titleError = s.title.isBlank()
        val daysError = s.days.isEmpty()
        val timeError = s.endMinutes?.let { it <= s.startMinutes } == true
        var reminder = s.reminderMinutes
        var customError = false
        if (s.customSelected) {
            val v = s.customText.toIntOrNull()
            if (v == null || v !in 0..ReminderOptions.MAX_CUSTOM_MINUTES) customError = true else reminder = v
        }
        if (titleError || daysError || timeError || customError) {
            _state.update {
                it.copy(titleError = titleError, daysError = daysError, timeError = timeError, customError = customError)
            }
            return
        }
        viewModelScope.launch {
            saveEventUseCase(
                ScheduleEvent(
                    id = if (isEditing) eventId else 0L,
                    scheduleId = scheduleId,
                    title = s.title.trim(),
                    daysMask = DayMask.of(s.days),
                    startMinutes = s.startMinutes,
                    endMinutes = s.endMinutes,
                    category = s.category,
                    reminderMinutes = reminder
                )
            )
            _finished.value = true
        }
    }

    fun delete() {
        if (!isEditing) return
        viewModelScope.launch {
            deleteEventUseCase(eventId)
            _finished.value = true
        }
    }
}
