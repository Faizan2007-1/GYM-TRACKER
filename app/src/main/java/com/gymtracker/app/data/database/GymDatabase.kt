package com.gymtracker.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gymtracker.app.data.dao.ExerciseDao
import com.gymtracker.app.data.dao.WeightDao
import com.gymtracker.app.data.dao.WorkoutDao
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.data.entities.SessionExerciseEntity
import com.gymtracker.app.data.entities.WeightRecordEntity
import com.gymtracker.app.data.entities.WorkoutSessionEntity

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        WeightRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun weightDao(): WeightDao

    companion object {
        @Volatile
        private var instance: GymDatabase? = null

        /** One database instance for the whole app (double-checked locking). */
        fun getInstance(context: Context): GymDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }

        private fun buildDatabase(context: Context): GymDatabase =
            Room.databaseBuilder(context.applicationContext, GymDatabase::class.java, "gym_tracker.db")
                .addCallback(object : Callback() {
                    // Runs once, when the database file is created for the first time.
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        ExerciseSeed.insertAll(db)
                    }
                })
                .build()
    }
}
