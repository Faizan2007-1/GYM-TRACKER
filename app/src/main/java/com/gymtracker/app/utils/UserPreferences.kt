package com.gymtracker.app.utils

import android.content.Context

/** Simple key-value settings (just the display name for now). */
class UserPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("gym_tracker_prefs", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString(KEY_NAME, DEFAULT_NAME) ?: DEFAULT_NAME
        set(value) = prefs.edit().putString(KEY_NAME, value).apply()

    private companion object {
        const val KEY_NAME = "user_name"
        const val DEFAULT_NAME = "Athlete"
    }
}
