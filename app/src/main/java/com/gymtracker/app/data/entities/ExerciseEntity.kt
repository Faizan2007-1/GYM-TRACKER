package com.gymtracker.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A predefined exercise (seeded the first time the database is created). */
@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: Int,
    val category: String,        // WorkoutCategory.name, e.g. "CHEST"
    val name: String,
    val targetMuscle: String,
    val description: String,
    val defaultSets: Int,
    val defaultReps: Int,
    val repUnit: String          // "reps" or "sec" (for timed exercises like Plank)
)
