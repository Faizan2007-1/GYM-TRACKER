package com.gymtracker.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.data.repository.GymRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Used by both the exercise list screen and the exercise details screen. */
class ExerciseViewModel(private val repository: GymRepository) : ViewModel() {

    private val _exercise = MutableStateFlow<ExerciseEntity?>(null)
    val exercise: StateFlow<ExerciseEntity?> = _exercise.asStateFlow()

    fun exercises(category: String): Flow<List<ExerciseEntity>> = repository.observeExercises(category)

    fun loadExercise(id: Int) {
        if (_exercise.value?.id == id) return // already loaded (e.g. after rotation)
        viewModelScope.launch { _exercise.value = repository.getExercise(id) }
    }
}
