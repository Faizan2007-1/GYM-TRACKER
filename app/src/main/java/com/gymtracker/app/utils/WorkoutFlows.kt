package com.gymtracker.app.utils

import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gymtracker.app.R
import com.gymtracker.app.viewmodel.SessionEvent
import com.gymtracker.app.viewmodel.WorkoutSessionViewModel

/**
 * Starts a workout for [category]. If a different workout is already running, asks
 * the user before discarding it. [onReady] runs when the workout can be shown.
 */
fun Fragment.requestStartWorkout(
    sessionViewModel: WorkoutSessionViewModel,
    category: WorkoutCategory,
    onReady: () -> Unit
) {
    val active = sessionViewModel.session.value
    when {
        active == null -> {
            sessionViewModel.startSession(category)
            onReady()
        }
        active.category == category -> onReady()
        else -> MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.confirm_start_title)
            .setMessage(getString(R.string.confirm_start_message, active.category.label))
            .setPositiveButton(R.string.discard_and_start) { _, _ ->
                sessionViewModel.discardSession()
                sessionViewModel.startSession(category)
                onReady()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}

/** Finishes the workout. Asks for confirmation if not every exercise is complete. */
fun Fragment.confirmAndFinish(sessionViewModel: WorkoutSessionViewModel) {
    val active = sessionViewModel.session.value ?: return
    if (active.doneCount == active.totalCount) {
        sessionViewModel.finishWorkout()
        return
    }
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.finish_partial_title)
        .setMessage(getString(R.string.finish_partial_message, active.doneCount, active.totalCount))
        .setPositiveButton(R.string.finish) { _, _ -> sessionViewModel.finishWorkout() }
        .setNegativeButton(R.string.keep_going, null)
        .show()
}

fun Fragment.confirmDiscard(sessionViewModel: WorkoutSessionViewModel) {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.confirm_discard_title)
        .setMessage(R.string.confirm_discard_message)
        .setPositiveButton(R.string.discard) { _, _ -> sessionViewModel.discardSession() }
        .setNegativeButton(R.string.cancel, null)
        .show()
}

/** Shows messages and the "workout saved" dialog for events coming from the session ViewModel. */
fun Fragment.observeSessionEvents(sessionViewModel: WorkoutSessionViewModel) {
    observe(sessionViewModel.events) { event ->
        when (event) {
            is SessionEvent.Saved -> showWorkoutSavedDialog(event.sessionId)
            SessionEvent.NoSetsCompleted -> toast(R.string.error_no_sets)
            SessionEvent.SaveFailed -> toast(R.string.error_save_workout)
        }
    }
}

private fun Fragment.toast(messageRes: Int) =
    Toast.makeText(requireContext(), messageRes, Toast.LENGTH_LONG).show()

private fun Fragment.showWorkoutSavedDialog(sessionId: Long) {
    val navController = findNavController()
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.workout_saved_title)
        .setMessage(R.string.workout_saved_message)
        .setCancelable(false)
        .setPositiveButton(R.string.view_details) { _, _ ->
            leaveWorkoutScreens(navController)
            navController.safeNavigate(R.id.historyDetailFragment, bundleOf(NavArgs.SESSION_ID to sessionId))
        }
        .setNegativeButton(R.string.done) { _, _ -> leaveWorkoutScreens(navController) }
        .show()
}

/** Goes back to the Workouts tab, or to Home when the workout was started from there. */
private fun leaveWorkoutScreens(navController: NavController) {
    if (!navController.popBackStack(R.id.workoutsFragment, false)) {
        navController.popBackStack(R.id.dashboardFragment, false)
    }
}
