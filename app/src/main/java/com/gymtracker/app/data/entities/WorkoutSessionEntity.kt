package com.gymtracker.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One finished workout. A row is only written when the user taps "Finish workout". */
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val startedAt: Long,
    val finishedAt: Long,
    val durationSeconds: Long,
    val completedExercises: Int,
    val totalExercises: Int,
    /** true when every exercise of the category was completed, false for a partial workout. */
    val isFullyCompleted: Boolean
)
