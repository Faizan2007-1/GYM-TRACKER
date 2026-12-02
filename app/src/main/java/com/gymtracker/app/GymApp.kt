package com.gymtracker.app

import android.app.Application
import com.gymtracker.app.data.database.GymDatabase
import com.gymtracker.app.data.repository.GymRepository
import com.gymtracker.app.utils.UserPreferences

/** Holds the single database, repository and preferences (simple manual dependency injection). */
class GymApp : Application() {
    val database: GymDatabase by lazy { GymDatabase.getInstance(this) }
    val repository: GymRepository by lazy { GymRepository(database) }
    val preferences: UserPreferences by lazy { UserPreferences(this) }
}
