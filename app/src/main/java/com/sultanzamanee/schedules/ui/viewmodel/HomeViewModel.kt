package com.sultanzamanee.schedules.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sultanzamanee.schedules.AppContainer
import com.sultanzamanee.schedules.domain.model.Schedule
import com.sultanzamanee.schedules.domain.model.ScheduleEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val schedules: List<Schedule> = emptyList(),
    val active: Schedule? = null
)

class HomeViewModel(container: AppContainer) : ViewModel() {
    private val repository = container.repository
    private val settings = container.settings
    private val deleteScheduleUseCase = container.deleteScheduleUseCase
    private val deleteEventUseCase = container.deleteEventUseCase

    val uiState: StateFlow<HomeUiState> =
        combine(repository.observeSchedules(), settings.activeScheduleId) { list, activeId ->
            HomeUiState(
                loading = false,
                schedules = list,
                active = list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    @OptIn(ExperimentalCoroutinesApi::class)
    val events: StateFlow<List<ScheduleEvent>> =
        uiState.map { it.active?.id }
            .distinctUntilChanged()
            .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeEvents(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectSchedule(id: Long) = settings.setActiveScheduleId(id)

    fun createSchedule(name: String) {
        viewModelScope.launch {
            val id = repository.createSchedule(name)
            settings.setActiveScheduleId(id)
        }
    }

    fun renameSchedule(id: Long, name: String) {
        viewModelScope.launch { repository.renameSchedule(id, name) }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch { deleteScheduleUseCase(id) }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch { deleteEventUseCase(id) }
    }
}
