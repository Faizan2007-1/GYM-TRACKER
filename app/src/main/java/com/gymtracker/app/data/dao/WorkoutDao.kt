package com.gymtracker.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.gymtracker.app.data.entities.SessionExerciseEntity
import com.gymtracker.app.data.entities.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

/** An abstract class (not an interface) so it can contain the @Transaction helper below. */
@Dao
abstract class WorkoutDao {

    @Insert
    abstract suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert
    abstract suspend fun insertExercises(items: List<SessionExerciseEntity>)

    /** Saves a session and its exercises together: either both are written or neither. */
    @Transaction
    open suspend fun saveSession(
        session: WorkoutSessionEntity,
        items: List<SessionExerciseEntity>
    ): Long {
        val sessionId = insertSession(session)
        insertExercises(items.map { it.copy(sessionId = sessionId) })
        return sessionId
    }

    @Query("SELECT * FROM workout_sessions ORDER BY finishedAt DESC")
    abstract fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COUNT(*) FROM workout_sessions")
    abstract fun observeSessionCount(): Flow<Int>

    @Query("SELECT * FROM workout_sessions WHERE finishedAt >= :since ORDER BY finishedAt DESC")
    abstract fun observeSessionsSince(since: Long): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    abstract suspend fun getSession(id: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY id")
    abstract suspend fun getSessionExercises(sessionId: Long): List<SessionExerciseEntity>

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    abstract suspend fun deleteSession(id: Long)
}
