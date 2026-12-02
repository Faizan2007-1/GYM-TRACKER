package com.gymtracker.app.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gymtracker.app.GymApp

/** Creates ViewModels with their dependencies (we do not use Hilt/Dagger). */
class GymViewModelFactory(private val app: GymApp) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = app.repository
        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(repository, app.preferences)
            modelClass.isAssignableFrom(WorkoutsViewModel::class.java) -> WorkoutsViewModel(repository)
            modelClass.isAssignableFrom(ExerciseViewModel::class.java) -> ExerciseViewModel(repository)
            modelClass.isAssignableFrom(WorkoutSessionViewModel::class.java) -> WorkoutSessionViewModel(repository)
            modelClass.isAssignableFrom(ProgressViewModel::class.java) -> ProgressViewModel(repository)
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(repository)
            modelClass.isAssignableFrom(HistoryDetailViewModel::class.java) -> HistoryDetailViewModel(repository)
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return viewModel as T
    }

    companion object {
        fun from(application: Application) = GymViewModelFactory(application as GymApp)
    }
}
