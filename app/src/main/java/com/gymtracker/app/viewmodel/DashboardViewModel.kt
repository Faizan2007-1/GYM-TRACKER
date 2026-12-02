package com.gymtracker.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymtracker.app.data.repository.GymRepository
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.UserPreferences
import com.gymtracker.app.utils.WorkoutCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class DashboardState(
    val userName: String = "",
    val totalWorkouts: Int = 0,
    val currentWeightKg: Double? = null,
    /** Workouts finished on Monday ... Sunday of the current week. */
    val weekCounts: List<Int> = List(7) { 0 },
    val todayIndex: Int = 0,
    val todayCategory: WorkoutCategory? = null,
    val todayExerciseCount: Int = 0,
    val todayCompleted: Boolean = false
) {
    val weekTotal: Int get() = weekCounts.sum()
}

class DashboardViewModel(
    repository: GymRepository,
    private val preferences: UserPreferences
) : ViewModel() {

    private val userName = MutableStateFlow(preferences.userName)

    // Every number on the dashboard is computed from the database flows below,
    // so the screen updates by itself whenever a workout or weight is saved.
    val state: StateFlow<DashboardState> = combine(
        userName,
        repository.observeSessionCount(),
        repository.observeLatestWeight(),
        repository.observeSessionsSince(DateUtils.startOfWeek()),
        repository.observeCategoryCounts()
    ) { name, totalCount, latestWeight, weekSessions, categoryCounts ->
        val now = System.currentTimeMillis()
        val todayCategory = WorkoutCategory.forDayOfWeek(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
        val startOfToday = DateUtils.startOfToday()

        val counts = MutableList(7) { 0 }
        weekSessions.forEach { counts[DateUtils.dayIndexMondayFirst(it.finishedAt)]++ }

        DashboardState(
            userName = name,
            totalWorkouts = totalCount,
            currentWeightKg = latestWeight?.weightKg,
            weekCounts = counts,
            todayIndex = DateUtils.dayIndexMondayFirst(now),
            todayCategory = todayCategory,
            todayExerciseCount = todayCategory?.let { categoryCounts[it.name] } ?: 0,
            todayCompleted = todayCategory != null && weekSessions.any {
                it.finishedAt >= startOfToday && it.category == todayCategory.name
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardState(userName = preferences.userName))

    fun updateName(newName: String) {
        preferences.userName = newName
        userName.value = newName
    }
}
