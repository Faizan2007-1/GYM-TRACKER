package com.gymtracker.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymtracker.app.data.repository.GymRepository
import com.gymtracker.app.utils.WorkoutCategory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CategoryItem(val category: WorkoutCategory, val exerciseCount: Int)

class WorkoutsViewModel(repository: GymRepository) : ViewModel() {

    val categories: StateFlow<List<CategoryItem>> = repository.observeCategoryCounts()
        .map { counts -> WorkoutCategory.values().map { CategoryItem(it, counts[it.name] ?: 0) } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            WorkoutCategory.values().map { CategoryItem(it, 0) }
        )
}
