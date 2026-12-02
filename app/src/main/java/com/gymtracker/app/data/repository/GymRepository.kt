package com.gymtracker.app.data.repository

import com.gymtracker.app.data.database.GymDatabase
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.data.entities.SessionExerciseEntity
import com.gymtracker.app.data.entities.WeightRecordEntity
import com.gymtracker.app.data.entities.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The only class the ViewModels talk to. It hides Room and the DAOs from the UI layer. */
class GymRepository(database: GymDatabase) {

    private val exerciseDao = database.exerciseDao()
    private val workoutDao = database.workoutDao()
    private val weightDao = database.weightDao()

    // ----- Exercises -----
    fun observeExercises(category: String): Flow<List<ExerciseEntity>> =
        exerciseDao.observeByCategory(category)

    suspend fun getExercises(category: String): List<ExerciseEntity> =
        exerciseDao.getByCategory(category)

    suspend fun getExercise(id: Int): ExerciseEntity? = exerciseDao.getById(id)

    /** Category name -> number of exercises. */
    fun observeCategoryCounts(): Flow<Map<String, Int>> =
        exerciseDao.observeCategoryCounts().map { rows -> rows.associate { it.category to it.count } }

    // ----- Workout sessions -----
    fun observeSessions(): Flow<List<WorkoutSessionEntity>> = workoutDao.observeAllSessions()

    fun observeSessionCount(): Flow<Int> = workoutDao.observeSessionCount()

    fun observeSessionsSince(since: Long): Flow<List<WorkoutSessionEntity>> =
        workoutDao.observeSessionsSince(since)

    suspend fun saveSession(session: WorkoutSessionEntity, items: List<SessionExerciseEntity>): Long =
        workoutDao.saveSession(session, items)

    suspend fun getSession(id: Long): WorkoutSessionEntity? = workoutDao.getSession(id)

    suspend fun getSessionExercises(id: Long): List<SessionExerciseEntity> =
        workoutDao.getSessionExercises(id)

    suspend fun deleteSession(id: Long) = workoutDao.deleteSession(id)

    // ----- Body weight -----
    fun observeWeights(): Flow<List<WeightRecordEntity>> = weightDao.observeAll()

    fun observeLatestWeight(): Flow<WeightRecordEntity?> = weightDao.observeLatest()

    suspend fun saveWeight(weightKg: Double, recordDate: Long) =
        weightDao.upsert(WeightRecordEntity(weightKg = weightKg, recordDate = recordDate))

    suspend fun deleteWeight(id: Long) = weightDao.deleteById(id)
}
