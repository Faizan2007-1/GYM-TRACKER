package com.gymtracker.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.data.entities.SessionExerciseEntity
import com.gymtracker.app.data.entities.WorkoutSessionEntity
import com.gymtracker.app.data.repository.GymRepository
import com.gymtracker.app.utils.WorkoutCategory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Live progress of one exercise during the running workout. */
data class ExerciseProgress(
    val exercise: ExerciseEntity,
    val setsDone: Int = 0,
    val weightKg: Double? = null
) {
    val isDone: Boolean get() = setsDone >= exercise.defaultSets
}

/** The workout the user is currently doing (not saved to the database until finished). */
data class ActiveSession(
    val category: WorkoutCategory,
    val startedAt: Long,
    val items: List<ExerciseProgress>
) {
    val totalCount: Int get() = items.size
    val doneCount: Int get() = items.count { it.isDone }
}

/** One-time messages for the UI. */
sealed interface SessionEvent {
    data class Saved(val sessionId: Long) : SessionEvent
    data object NoSetsCompleted : SessionEvent
    data object SaveFailed : SessionEvent
}

/**
 * Shared by all workout screens (it is scoped to the Activity), so the running workout
 * survives navigating between the exercise list, exercise details and other tabs.
 */
class WorkoutSessionViewModel(private val repository: GymRepository) : ViewModel() {

    private val _session = MutableStateFlow<ActiveSession?>(null)
    val session: StateFlow<ActiveSession?> = _session.asStateFlow()

    // A Channel delivers each event once, so rotating the screen never replays it.
    private val eventChannel = Channel<SessionEvent>(Channel.BUFFERED)
    val events: Flow<SessionEvent> = eventChannel.receiveAsFlow()

    private var isSaving = false

    fun startSession(category: WorkoutCategory) {
        if (_session.value != null) return
        viewModelScope.launch {
            val exercises = repository.getExercises(category.name)
            if (_session.value == null && exercises.isNotEmpty()) {
                _session.value = ActiveSession(
                    category = category,
                    startedAt = System.currentTimeMillis(),
                    items = exercises.map { ExerciseProgress(it) }
                )
            }
        }
    }

    fun discardSession() {
        _session.value = null
    }

    fun completeSet(exerciseId: Int) = updateExercise(exerciseId) {
        if (it.setsDone < it.exercise.defaultSets) it.copy(setsDone = it.setsDone + 1) else it
    }

    fun undoSet(exerciseId: Int) = updateExercise(exerciseId) {
        it.copy(setsDone = (it.setsDone - 1).coerceAtLeast(0))
    }

    /** Marks every set done, or resets the exercise if it was already done. */
    fun toggleExerciseDone(exerciseId: Int) = updateExercise(exerciseId) {
        if (it.isDone) it.copy(setsDone = 0) else it.copy(setsDone = it.exercise.defaultSets)
    }

    fun setWeight(exerciseId: Int, weightKg: Double?) = updateExercise(exerciseId) {
        it.copy(weightKg = weightKg)
    }

    private fun updateExercise(exerciseId: Int, change: (ExerciseProgress) -> ExerciseProgress) {
        _session.update { current ->
            current?.copy(items = current.items.map { if (it.exercise.id == exerciseId) change(it) else it })
        }
    }

    /** Saves the workout to Room. Ignores repeated taps while a save is running. */
    fun finishWorkout() {
        val active = _session.value ?: return
        if (isSaving) return
        if (active.items.none { it.setsDone > 0 }) {
            eventChannel.trySend(SessionEvent.NoSetsCompleted)
            return
        }
        isSaving = true
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val session = WorkoutSessionEntity(
                    category = active.category.name,
                    startedAt = active.startedAt,
                    finishedAt = now,
                    durationSeconds = ((now - active.startedAt) / 1000).coerceAtLeast(0),
                    completedExercises = active.doneCount,
                    totalExercises = active.totalCount,
                    isFullyCompleted = active.doneCount == active.totalCount
                )
                val items = active.items.filter { it.setsDone > 0 }.map {
                    SessionExerciseEntity(
                        sessionId = 0, // filled in by the DAO transaction
                        exerciseId = it.exercise.id,
                        exerciseName = it.exercise.name,
                        targetMuscle = it.exercise.targetMuscle,
                        setsCompleted = it.setsDone,
                        targetSets = it.exercise.defaultSets,
                        reps = it.exercise.defaultReps,
                        repUnit = it.exercise.repUnit,
                        weightKg = it.weightKg,
                        isCompleted = it.isDone
                    )
                }
                val sessionId = repository.saveSession(session, items)
                _session.value = null
                eventChannel.send(SessionEvent.Saved(sessionId))
            } catch (e: Exception) {
                eventChannel.send(SessionEvent.SaveFailed)
            } finally {
                isSaving = false
            }
        }
    }
}
