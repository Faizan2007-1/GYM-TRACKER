package com.gymtracker.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymtracker.app.data.entities.SessionExerciseEntity
import com.gymtracker.app.data.entities.WorkoutSessionEntity
import com.gymtracker.app.data.repository.GymRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** History list. `null` means "still loading", so the empty state does not flash on screen. */
class HistoryViewModel(repository: GymRepository) : ViewModel() {

    val sessions: StateFlow<List<WorkoutSessionEntity>?> = repository.observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class SessionDetail(
    val session: WorkoutSessionEntity,
    val exercises: List<SessionExerciseEntity>
)

class HistoryDetailViewModel(private val repository: GymRepository) : ViewModel() {

    private val _detail = MutableStateFlow<SessionDetail?>(null)
    val detail: StateFlow<SessionDetail?> = _detail.asStateFlow()

    private val _notFound = MutableStateFlow(false)
    val notFound: StateFlow<Boolean> = _notFound.asStateFlow()

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    fun load(sessionId: Long) {
        if (_detail.value?.session?.id == sessionId) return
        viewModelScope.launch {
            val session = repository.getSession(sessionId)
            if (session == null) {
                _notFound.value = true
            } else {
                _detail.value = SessionDetail(session, repository.getSessionExercises(sessionId))
            }
        }
    }

    fun deleteSession() {
        val id = _detail.value?.session?.id ?: return
        viewModelScope.launch {
            repository.deleteSession(id)
            _deleted.value = true
        }
    }
}
