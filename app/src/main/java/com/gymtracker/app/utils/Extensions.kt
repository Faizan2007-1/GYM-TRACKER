package com.gymtracker.app.utils

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.navOptions
import com.gymtracker.app.R
import com.gymtracker.app.viewmodel.GymViewModelFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private val defaultNavOptions = navOptions {
    anim {
        enter = R.anim.slide_in_right
        exit = R.anim.fade_out
        popEnter = R.anim.fade_in
        popExit = R.anim.slide_out_right
    }
}

/** Navigates to [destinationId] unless we are already there (prevents double-tap duplicates). */
fun NavController.safeNavigate(@IdRes destinationId: Int, args: Bundle? = null) {
    if (currentDestination?.id == destinationId) return
    navigate(destinationId, args, defaultNavOptions)
}

/** Shortcut for `by viewModels { gymFactory() }` in fragments. */
fun Fragment.gymFactory(): GymViewModelFactory = GymViewModelFactory.from(requireActivity().application)

/**
 * Collects a Flow only while the fragment's view is at least STARTED.
 * Collection stops in the background and restarts automatically (lifecycle-aware).
 */
fun <T> Fragment.observe(flow: Flow<T>, action: suspend (T) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect { action(it) }
        }
    }
}

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

/** Rounded gradient background in the category's colors. */
fun WorkoutCategory.gradientBackground(cornerRadiusPx: Float, shape: Int = GradientDrawable.RECTANGLE): GradientDrawable =
    GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(colorStart, colorEnd)).apply {
        this.shape = shape
        if (shape == GradientDrawable.RECTANGLE) cornerRadius = cornerRadiusPx
    }
