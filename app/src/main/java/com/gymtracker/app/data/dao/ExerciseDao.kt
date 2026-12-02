package com.gymtracker.app.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.gymtracker.app.data.entities.ExerciseEntity
import kotlinx.coroutines.flow.Flow

/** Result row for "how many exercises per category". */
data class CategoryCount(val category: String, val count: Int)

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises WHERE category = :category ORDER BY id")
    fun observeByCategory(category: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE category = :category ORDER BY id")
    suspend fun getByCategory(category: String): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: Int): ExerciseEntity?

    @Query("SELECT category, COUNT(*) AS count FROM exercises GROUP BY category")
    fun observeCategoryCounts(): Flow<List<CategoryCount>>
}
