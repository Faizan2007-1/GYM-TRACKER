package com.gymtracker.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** What the user did for one exercise inside a saved workout session. */
@Entity(
    tableName = "session_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE // deleting a session deletes its exercises
        )
    ],
    indices = [Index("sessionId")]
)
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Int,
    val exerciseName: String,
    val targetMuscle: String,
    val setsCompleted: Int,
    val targetSets: Int,
    val reps: Int,
    val repUnit: String,
    val weightKg: Double?,
    val isCompleted: Boolean
)
