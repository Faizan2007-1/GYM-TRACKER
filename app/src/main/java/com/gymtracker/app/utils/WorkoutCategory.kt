package com.gymtracker.app.utils

import androidx.annotation.DrawableRes
import com.gymtracker.app.R
import java.util.Calendar

/** The six workout categories, with their label, icon and gradient colors. */
enum class WorkoutCategory(
    val label: String,
    val tagline: String,
    @DrawableRes val iconRes: Int,
    val colorStart: Int,
    val colorEnd: Int
) {
    CHEST("Chest", "Press & fly", R.drawable.ic_fitness, 0xFF36D6A5.toInt(), 0xFF1E9E7E.toInt()),
    BACK("Back", "Pull & row", R.drawable.ic_body, 0xFF4C8DFF.toInt(), 0xFF2F5BD6.toInt()),
    LEGS("Legs", "Squat & drive", R.drawable.ic_run, 0xFF5FCB6B.toInt(), 0xFF2F9A4A.toInt()),
    SHOULDERS("Shoulders", "Press & raise", R.drawable.ic_body, 0xFFB66DFF.toInt(), 0xFF7A3FE0.toInt()),
    ARMS("Arms", "Curl & push", R.drawable.ic_fitness, 0xFFFF8A5B.toInt(), 0xFFE5533D.toInt()),
    ABS("Abs", "Core strength", R.drawable.ic_bolt, 0xFFF5A524.toInt(), 0xFFD97706.toInt());

    companion object {
        fun fromName(name: String?): WorkoutCategory =
            values().firstOrNull { it.name == name } ?: CHEST

        /**
         * Weekly plan used for "Today's workout". Takes Calendar.DAY_OF_WEEK.
         * Returns null on Sunday (rest day).
         */
        fun forDayOfWeek(dayOfWeek: Int): WorkoutCategory? = when (dayOfWeek) {
            Calendar.MONDAY -> CHEST
            Calendar.TUESDAY -> BACK
            Calendar.WEDNESDAY -> LEGS
            Calendar.THURSDAY -> SHOULDERS
            Calendar.FRIDAY -> ARMS
            Calendar.SATURDAY -> ABS
            else -> null
        }
    }
}
