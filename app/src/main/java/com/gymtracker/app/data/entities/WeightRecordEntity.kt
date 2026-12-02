package com.gymtracker.app.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A body weight entry. [recordDate] is the selected day as UTC-midnight milliseconds
 * (the same format the Material date picker returns). It is unique, so saving a second
 * weight for the same day replaces the first one instead of creating a duplicate.
 */
@Entity(tableName = "weight_records", indices = [Index(value = ["recordDate"], unique = true)])
data class WeightRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Double,
    val recordDate: Long
)
