package com.gymtracker.app.ui.workouts

import android.os.Bundle
import android.os.SystemClock
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.gymtracker.app.R
import com.gymtracker.app.adapters.ExerciseAdapter
import com.gymtracker.app.adapters.ExerciseRow
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.databinding.FragmentExerciseListBinding
import com.gymtracker.app.utils.NavArgs
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.confirmAndFinish
import com.gymtracker.app.utils.confirmDiscard
import com.gymtracker.app.utils.dp
import com.gymtracker.app.utils.gradientBackground
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.utils.observeSessionEvents
import com.gymtracker.app.utils.requestStartWorkout
import com.gymtracker.app.utils.safeNavigate
import com.gymtracker.app.viewmodel.ActiveSession
import com.gymtracker.app.viewmodel.ExerciseViewModel
import com.gymtracker.app.viewmodel.WorkoutSessionViewModel
import kotlinx.coroutines.flow.combine

/** Exercises of one category, with live workout progress and the Start / Finish buttons. */
class ExerciseListFragment : Fragment(R.layout.fragment_exercise_list) {

    private var _binding: FragmentExerciseListBinding? = null
    private val binding get() = _binding!!

    private val exerciseViewModel: ExerciseViewModel by viewModels { gymFactory() }
    private val sessionViewModel: WorkoutSessionViewModel by activityViewModels { gymFactory() }

    private lateinit var category: WorkoutCategory
    private lateinit var adapter: ExerciseAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentExerciseListBinding.bind(view)
        category = WorkoutCategory.fromName(requireArguments().getString(NavArgs.CATEGORY))

        setupHeader()
        adapter = ExerciseAdapter { row ->
            findNavController().safeNavigate(
                R.id.exerciseDetailFragment,
                bundleOf(NavArgs.EXERCISE_ID to row.exercise.id)
            )
        }
        binding.rvExercises.adapter = adapter

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnStart.setOnClickListener {
            requestStartWorkout(sessionViewModel, category) { /* stay here, the screen updates itself */ }
        }
        binding.btnFinish.setOnClickListener { confirmAndFinish(sessionViewModel) }
        binding.btnDiscard.setOnClickListener { confirmDiscard(sessionViewModel) }

        // Combine the exercise list (database) with the running workout (session ViewModel).
        val screenState = combine(
            exerciseViewModel.exercises(category.name),
            sessionViewModel.session
        ) { exercises, session -> exercises to session?.takeIf { it.category == category } }
        observe(screenState) { (exercises, session) -> render(exercises, session) }

        observeSessionEvents(sessionViewModel)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupHeader() = with(binding) {
        tvListTitle.text = category.label
        banner.background = category.gradientBackground(requireContext().dp(24).toFloat())
        ivBannerIcon.setImageResource(category.iconRes)
        tvBannerTitle.text = getString(R.string.day_title_format, category.label)
    }

    private fun render(exercises: List<ExerciseEntity>, session: ActiveSession?) = with(binding) {
        tvBannerSubtitle.text = getString(R.string.exercise_count_format, exercises.size) + " · " + category.tagline

        adapter.submitList(exercises.map { exercise ->
            val progress = session?.items?.firstOrNull { it.exercise.id == exercise.id }
            ExerciseRow(
                exercise = exercise,
                setsDone = progress?.setsDone ?: 0,
                isDone = progress?.isDone ?: false,
                sessionActive = progress != null
            )
        })

        cardSession.isVisible = session != null
        btnStart.isVisible = session == null
        if (session != null) {
            progressSession.max = session.totalCount
            progressSession.setProgressCompat(session.doneCount, true)
            tvSessionProgress.text = getString(R.string.session_progress_format, session.doneCount, session.totalCount)
            chronometer.base = SystemClock.elapsedRealtime() - (System.currentTimeMillis() - session.startedAt)
            chronometer.start()
        } else {
            chronometer.stop()
        }
    }
}
