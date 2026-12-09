package com.sultanzamanee.schedules.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sultanzamanee.schedules.SchedulesApp

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(schedulesApp().container) }
        initializer { EventEditorViewModel(schedulesApp().container, createSavedStateHandle()) }
    }
}

private fun CreationExtras.schedulesApp(): SchedulesApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SchedulesApp
