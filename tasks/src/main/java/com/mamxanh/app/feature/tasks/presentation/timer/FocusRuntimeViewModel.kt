package com.mamxanh.app.feature.tasks.presentation.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamxanh.app.feature.tasks.domain.repository.ActiveFocusState
import com.mamxanh.app.feature.tasks.domain.repository.FocusSessionCommands
import com.mamxanh.app.feature.tasks.domain.repository.FocusSnapshot
import com.mamxanh.app.feature.tasks.domain.repository.FocusSnapshotRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class FocusRuntimeViewModel(
    private val repository: FocusSnapshotRepository,
    private val commands: FocusSessionCommands,
) : ViewModel() {
    private val operations = Mutex()
    private val snapshot = MutableStateFlow<FocusSnapshot?>(null)
    val state = snapshot.asStateFlow()
    private var active = false

    init {
        viewModelScope.launch {
            recover()
            repository.changes.collect { refresh() }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                if (active) tick()
            }
        }
    }

    fun foreground(value: Boolean) {
        if (active == value) return
        active = value
        viewModelScope.launch {
            if (value) refresh() else recover()
        }
    }

    private suspend fun refresh() {
        operations.withLock { snapshot.value = withContext(Dispatchers.IO) { repository.load() } }
    }

    private suspend fun recover() {
        operations.withLock {
            snapshot.value =
                withContext(Dispatchers.IO) {
                    commands.recover()
                    repository.load()
                }
        }
    }

    private suspend fun tick() {
        operations.withLock {
            if (!active) return
            val running =
                snapshot.value
                    ?.active
                    .orEmpty()
                    .filter { it.session.state == ActiveFocusState.Running }
            if (running.isEmpty()) return
            withContext(Dispatchers.IO) { running.forEach { commands.tick(it.session.id) } }
        }
    }
}
