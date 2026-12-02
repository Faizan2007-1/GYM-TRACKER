# GYM TRACKER (Android, Kotlin, XML)

Dark premium fitness app: Dashboard, Workout Plans, Exercise Details + live workout session,
Progress Tracker (body weight + chart) and Workout History. All data is stored locally with Room.

## Open and run
1. Install **Android Studio Koala (2024.1.1) or newer** (needs JDK 17+; the bundled one is fine).
2. `File > Open` and choose the `GymTracker` folder. Wait for Gradle sync (needs internet the first time).
3. Press **Run** (emulator or phone, Android 7.0 / API 24 or newer).
4. Unit tests: right-click `app/src/test` > Run Tests (validation tests).

If Studio asks to upgrade AGP/Gradle, you can decline. These versions are consistent:
Gradle 8.7, AGP 8.5.2, Kotlin 1.9.24, KSP 1.9.24-1.0.20, Room 2.6.1, Navigation 2.7.7,
Lifecycle 2.8.4, Material 1.12.0, compileSdk/targetSdk 34, minSdk 24.

## Packages (`com.gymtracker.app`)
- `data/entities`, `data/dao`, `data/database`, `data/repository`: Room (4 tables), seed data, one repository
- `viewmodel`: one ViewModel per screen + `WorkoutSessionViewModel` (shared, holds the running workout) + factory
- `ui/dashboard|workouts|progress|history`: fragments (+ two custom Canvas views for the charts)
- `adapters`: RecyclerView ListAdapters with DiffUtil
- `utils`: category enum, date/format helpers, input validation, navigation + lifecycle helpers

## How it works (short)
- **Workout flow:** Workouts > category > *Start workout* > open an exercise > *Complete set* (or *Mark done*)
  > *Finish workout*. Only *Finish* writes to Room (session + exercises in one transaction).
  Opening a screen never marks anything complete. Finishing early saves a "Partial" workout.
- **Dashboard** numbers come from Room Flows, so they update automatically after saving.
  "Today's workout" follows a fixed weekly plan (Mon Chest, Tue Back, Wed Legs, Thu Shoulders,
  Fri Arms, Sat Abs, Sun rest). Weekly goal ring uses a goal of 4 workouts (`WEEKLY_GOAL`).
- **Weight:** 20-500 kg, one entry per date (saving the same date again replaces it), no future dates.
- **Name/profile:** tap the avatar on the dashboard.

## Known limits
- A workout that is still running (not finished) lives in memory. It survives rotation and navigation
  but is lost if Android kills the app process.
- Exercise "illustrations" are vector icons on category gradients, not custom artwork.
- There is no Compose, Firebase, Hilt, or chart library. Charts are drawn with Canvas.
