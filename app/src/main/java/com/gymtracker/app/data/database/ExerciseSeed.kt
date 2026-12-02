package com.gymtracker.app.data.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.WorkoutCategory.ABS
import com.gymtracker.app.utils.WorkoutCategory.ARMS
import com.gymtracker.app.utils.WorkoutCategory.BACK
import com.gymtracker.app.utils.WorkoutCategory.CHEST
import com.gymtracker.app.utils.WorkoutCategory.LEGS
import com.gymtracker.app.utils.WorkoutCategory.SHOULDERS

/** The predefined exercise list that is written into the database on first launch. */
object ExerciseSeed {

    private class Seed(
        val category: WorkoutCategory,
        val name: String,
        val muscle: String,
        val description: String,
        val sets: Int,
        val reps: Int,
        val unit: String = "reps"
    )

    private val exercises = listOf(
        // Chest
        Seed(CHEST, "Bench Press", "Chest, triceps",
            "Lie flat on a bench, lower the bar to your mid chest, then press it up until your arms are straight.", 4, 8),
        Seed(CHEST, "Incline Dumbbell Press", "Upper chest, shoulders",
            "Set the bench to a slight incline and press the dumbbells up and slightly together above your chest.", 3, 10),
        Seed(CHEST, "Chest Fly", "Chest",
            "With soft elbows, open your arms wide and bring the weights back together in a hugging motion.", 3, 12),
        Seed(CHEST, "Push-ups", "Chest, triceps, core",
            "Keep your body in a straight line and lower your chest to the floor, then push back up.", 3, 15),
        // Back
        Seed(BACK, "Lat Pulldown", "Lats, biceps",
            "Pull the bar down to your upper chest by driving your elbows toward your hips.", 4, 10),
        Seed(BACK, "Seated Cable Row", "Mid back, lats",
            "Sit tall and pull the handle to your stomach, squeezing your shoulder blades together.", 3, 12),
        Seed(BACK, "Deadlift", "Lower back, glutes, hamstrings",
            "Keep the bar close, back flat, and stand up by pushing the floor away with your legs.", 3, 6),
        // Legs
        Seed(LEGS, "Squats", "Quadriceps, glutes",
            "Keep your chest up and sit your hips down and back until your thighs are parallel, then stand.", 4, 8),
        Seed(LEGS, "Leg Press", "Quadriceps, glutes",
            "Press the platform away with your whole foot and stop just before your knees lock out.", 3, 12),
        Seed(LEGS, "Lunges", "Quadriceps, glutes, hamstrings",
            "Step forward, lower until both knees are bent about 90 degrees, then push back to standing.", 3, 10),
        Seed(LEGS, "Leg Extension", "Quadriceps",
            "Sit in the machine and straighten your legs, pause at the top, and lower slowly.", 3, 12),
        // Shoulders
        Seed(SHOULDERS, "Shoulder Press", "Shoulders, triceps",
            "Press the weight overhead from shoulder height until your arms are straight, without arching your back.", 4, 8),
        Seed(SHOULDERS, "Lateral Raises", "Side shoulders",
            "Raise the dumbbells out to your sides to shoulder height with a slight bend in your elbows.", 3, 12),
        Seed(SHOULDERS, "Front Raises", "Front shoulders",
            "Lift the weights straight in front of you to shoulder height, then lower with control.", 3, 12),
        // Arms
        Seed(ARMS, "Bicep Curls", "Biceps",
            "Keep your elbows pinned to your sides and curl the weight up, then lower slowly.", 3, 10),
        Seed(ARMS, "Hammer Curls", "Biceps, forearms",
            "Hold the dumbbells with palms facing each other and curl them up without swinging.", 3, 10),
        Seed(ARMS, "Tricep Pushdown", "Triceps",
            "Keep your elbows by your ribs and push the cable handle down until your arms are straight.", 3, 12),
        // Abs
        Seed(ABS, "Crunches", "Upper abs",
            "Lie on your back with knees bent and lift your shoulders off the floor by squeezing your abs.", 3, 15),
        Seed(ABS, "Plank", "Core",
            "Hold a straight line from head to heels on your forearms and toes. Do not let your hips sag.", 3, 45, "sec"),
        Seed(ABS, "Leg Raises", "Lower abs",
            "Lie flat and raise your straight legs to vertical, then lower them slowly without touching the floor.", 3, 12)
    )

    fun insertAll(db: SupportSQLiteDatabase) {
        exercises.forEachIndexed { index, seed ->
            val values = ContentValues().apply {
                put("id", index + 1)
                put("category", seed.category.name)
                put("name", seed.name)
                put("targetMuscle", seed.muscle)
                put("description", seed.description)
                put("defaultSets", seed.sets)
                put("defaultReps", seed.reps)
                put("repUnit", seed.unit)
            }
            db.insert("exercises", SQLiteDatabase.CONFLICT_REPLACE, values)
        }
    }
}
