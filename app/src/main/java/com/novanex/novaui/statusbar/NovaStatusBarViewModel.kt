package com.novanex.novaui.statusbar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.StateFlow

class NovaStatusBarViewModel(
    private val repository: NovaSystemStatusRepository
) : ViewModel() {

    val statusState: StateFlow<NovaStatusBarState> = repository.state

    fun onStart() {
        repository.start()
    }

    fun onResume() {
        repository.refreshAll()
    }

    fun onStop() {
        repository.stop()
    }

    override fun onCleared() {
        repository.stop()
        super.onCleared()
    }

    class Factory(
        private val repository: NovaSystemStatusRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NovaStatusBarViewModel(repository) as T
        }
    }
}
