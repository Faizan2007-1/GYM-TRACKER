package com.gymtracker.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gymtracker.app.data.entities.WeightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightDao {

    /** REPLACE + unique date index = one entry per day. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: WeightRecordEntity)

    @Query("SELECT * FROM weight_records ORDER BY recordDate DESC")
    fun observeAll(): Flow<List<WeightRecordEntity>>

    @Query("SELECT * FROM weight_records ORDER BY recordDate DESC LIMIT 1")
    fun observeLatest(): Flow<WeightRecordEntity?>

    @Query("DELETE FROM weight_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
