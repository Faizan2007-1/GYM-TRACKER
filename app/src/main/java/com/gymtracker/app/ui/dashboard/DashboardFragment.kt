package com.gymtracker.app.ui.dashboard

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gymtracker.app.R
import com.gymtracker.app.adapters.QuickCategoryAdapter
import com.gymtracker.app.databinding.DialogProfileBinding
import com.gymtracker.app.databinding.FragmentDashboardBinding
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.Formatters
import com.gymtracker.app.utils.NavArgs
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.utils.requestStartWorkout
import com.gymtracker.app.utils.safeNavigate
import com.gymtracker.app.viewmodel.ActiveSession
import com.gymtracker.app.viewmodel.DashboardState
import com.gymtracker.app.viewmodel.DashboardViewModel
import com.gymtracker.app.viewmodel.WorkoutSessionViewModel
import kotlin.math.min

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels { gymFactory() }
    private val sessionViewModel: WorkoutSessionViewModel by activityViewModels { gymFactory() }

    // Latest values, so the "today" card can combine database stats with the running workout.
    private var state = DashboardState()
    private var activeSession: ActiveSession? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDashboardBinding.bind(view)

        binding.rvQuickCategories.adapter = QuickCategoryAdapter { openCategory(it) }.also {
            it.submitList(WorkoutCategory.values().toList())
        }
        binding.avatarContainer.setOnClickListener { showProfileDialog() }
        binding.btnStartWorkout.setOnClickListener { onStartClicked() }

        observe(viewModel.state) { newState ->
            state = newState
            render()
        }
        observe(sessionViewModel.session) { session ->
            activeSession = session
            renderTodayCard()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render() = with(binding) {
        tvGreeting.text = DateUtils.greeting()
        tvDate.text = DateUtils.formatHeaderDate()
        tvUserName.text = state.userName
        tvAvatarInitial.text = state.userName.trim().take(1).uppercase()

        tvStatWorkouts.text = state.totalWorkouts.toString()
        tvStatWeight.text = state.currentWeightKg?.let { Formatters.kg(it) } ?: "--"

        val total = state.weekTotal
        progressWeekly.max = WEEKLY_GOAL
        progressWeekly.setProgressCompat(min(total, WEEKLY_GOAL), true)
        tvWeekRing.text = "$total/$WEEKLY_GOAL"
        tvWeekSummary.text = getString(R.string.weekly_summary, total, WEEKLY_GOAL)
        tvWeekHint.setText(
            when {
                total == 0 -> R.string.weekly_hint_start
                total >= WEEKLY_GOAL -> R.string.weekly_hint_goal
                else -> R.string.weekly_hint_keep_going
            }
        )
        weeklyBars.setData(state.weekCounts, state.todayIndex)

        renderTodayCard()
    }

    private fun renderTodayCard() {
        val b = _binding ?: return
        val active = activeSession
        val today = state.todayCategory
        when {
            active != null -> {
                b.tvTodayTitle.text = getString(R.string.in_progress_title, active.category.label)
                b.tvTodaySubtitle.text = getString(R.string.in_progress_subtitle, active.doneCount, active.totalCount)
                b.btnStartWorkout.setText(R.string.resume_workout)
            }
            today == null -> {
                b.tvTodayTitle.setText(R.string.rest_day_title)
                b.tvTodaySubtitle.setText(R.string.rest_day_subtitle)
                b.btnStartWorkout.setText(R.string.choose_workout)
            }
            else -> {
                b.tvTodayTitle.text = getString(R.string.day_title_format, today.label)
                b.tvTodaySubtitle.text = if (state.todayCompleted) {
                    getString(R.string.today_done_suffix)
                } else {
                    getString(R.string.today_subtitle_format, state.todayExerciseCount, today.tagline)
                }
                b.btnStartWorkout.setText(R.string.start_workout)
            }
        }
    }

    private fun onStartClicked() {
        val target = activeSession?.category ?: state.todayCategory
        if (target == null) {
            // Rest day: let the user pick any workout.
            findNavController().safeNavigate(R.id.workoutsFragment)
            return
        }
        requestStartWorkout(sessionViewModel, target) { openCategory(target) }
    }

    private fun openCategory(category: WorkoutCategory) {
        findNavController().safeNavigate(R.id.exerciseListFragment, bundleOf(NavArgs.CATEGORY to category.name))
    }

    /** Lets the user change the display name shown on the dashboard. */
    private fun showProfileDialog() {
        val dialogBinding = DialogProfileBinding.inflate(layoutInflater)
        dialogBinding.etName.setText(state.userName)
        dialogBinding.etName.setSelection(dialogBinding.etName.length())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.profile_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save, null) // real click handler set below (to keep it open on errors)
            .setNegativeButton(R.string.cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val name = dialogBinding.etName.text?.toString()?.trim().orEmpty()
                when {
                    name.isEmpty() -> dialogBinding.tilName.error = getString(R.string.error_name_empty)
                    name.length > MAX_NAME_LENGTH -> dialogBinding.tilName.error = getString(R.string.error_name_long)
                    else -> {
                        viewModel.updateName(name)
                        dialog.dismiss()
                    }
                }
            }
        }
        dialog.show()
    }

    private companion object {
        const val WEEKLY_GOAL = 4
        const val MAX_NAME_LENGTH = 24
    }
}
