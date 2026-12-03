package com.nyp.scaffoldingapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.ui.data.FriendCalendarRepository
import com.nyp.scaffoldingapp.ui.data.Task
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.time.LocalDateTime

sealed interface SyncState {
    data object Idle : SyncState
    data object Loading : SyncState
    data class Success(val friendTasks: List<Task>, val syncedAt: LocalDateTime) : SyncState
    data class Error(val message: String) : SyncState
}

class CalendarSyncViewModel(
    private val repository: FriendCalendarRepository = FriendCalendarRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<SyncState>(SyncState.Idle)
    val state: StateFlow<SyncState> = _state.asStateFlow()

    private var syncJob: Job? = null

    fun sync() {
        syncJob?.cancel()   // a second tap restarts instead of stacking requests
        syncJob = viewModelScope.launch {
            _state.value = SyncState.Loading
            _state.value = try {
                val tasks = withTimeout(5_000) { repository.fetchFriendTasks() }
                SyncState.Success(tasks, LocalDateTime.now())
            } catch (e: TimeoutCancellationException) {
                SyncState.Error("Syncing is taking too long. Please try again.")
            } catch (e: IOException) {
                SyncState.Error("Couldn't reach your friends' calendars. Check your connection and try again.")
            }
        }
    }
}