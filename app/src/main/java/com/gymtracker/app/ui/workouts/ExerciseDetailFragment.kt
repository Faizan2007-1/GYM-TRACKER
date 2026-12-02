package com.gymtracker.app.ui.workouts

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.gymtracker.app.R
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.databinding.FragmentExerciseDetailBinding
import com.gymtracker.app.utils.Formatters
import com.gymtracker.app.utils.NavArgs
import com.gymtracker.app.utils.WeightValidator
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.confirmAndFinish
import com.gymtracker.app.utils.dp
import com.gymtracker.app.utils.gradientBackground
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.utils.observeSessionEvents
import com.gymtracker.app.utils.requestStartWorkout
import com.gymtracker.app.viewmodel.ActiveSession
import com.gymtracker.app.viewmodel.ExerciseViewModel
import com.gymtracker.app.viewmodel.WorkoutSessionViewModel
import kotlinx.coroutines.flow.combine

/** Screen 3: exercise details plus set tracking while a workout is running. */
class ExerciseDetailFragment : Fragment(R.layout.fragment_exercise_detail) {

    private var _binding: FragmentExerciseDetailBinding? = null
    private val binding get() = _binding!!

    private val exerciseViewModel: ExerciseViewModel by viewModels { gymFactory() }
    private val sessionViewModel: WorkoutSessionViewModel by activityViewModels { gymFactory() }

    private var exerciseId = -1
    private var weightFieldInitialized = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentExerciseDetailBinding.bind(view)
        exerciseId = requireArguments().getInt(NavArgs.EXERCISE_ID)
        weightFieldInitialized = false

        exerciseViewModel.loadExercise(exerciseId)

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnStart.setOnClickListener {
            val exercise = exerciseViewModel.exercise.value ?: return@setOnClickListener
            requestStartWorkout(sessionViewModel, WorkoutCategory.fromName(exercise.category)) { }
        }
        binding.btnCompleteSet.setOnClickListener { sessionViewModel.completeSet(exerciseId) }
        binding.btnUndoSet.setOnClickListener { sessionViewModel.undoSet(exerciseId) }
        binding.btnMarkDone.setOnClickListener { sessionViewModel.toggleExerciseDone(exerciseId) }
        binding.btnFinish.setOnClickListener { confirmAndFinish(sessionViewModel) }

        // Optional weight: only valid numbers are stored in the session.
        binding.etWeight.doAfterTextChanged { text ->
            when (val result = WeightValidator.validateLiftWeight(text?.toString())) {
                is WeightValidator.Result.Valid -> {
                    binding.tilWeight.error = null
                    sessionViewModel.setWeight(exerciseId, result.value)
                }
                is WeightValidator.Result.Invalid -> binding.tilWeight.error = when (result.error) {
                    WeightValidator.Error.OUT_OF_RANGE ->
                        getString(R.string.error_lift_range, WeightValidator.MAX_LIFT_KG)
                    else -> getString(R.string.error_weight_invalid)
                }
            }
        }

        observe(exerciseViewModel.exercise) { exercise -> exercise?.let { renderExercise(it) } }
        val screenState = combine(exerciseViewModel.exercise, sessionViewModel.session) { exercise, session ->
            exercise to session
        }
        observe(screenState) { (exercise, session) -> exercise?.let { renderSession(it, session) } }

        observeSessionEvents(sessionViewModel)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** Static information about the exercise. */
    private fun renderExercise(exercise: ExerciseEntity) = with(binding) {
        val category = WorkoutCategory.fromName(exercise.category)
        hero.background = category.gradientBackground(requireContext().dp(24).toFloat())
        ivExerciseIcon.setImageResource(category.iconRes)
        tvExerciseName.text = exercise.name
        tvExerciseMuscle.text = exercise.targetMuscle
        tvSetsValue.text = exercise.defaultSets.toString()
        tvRepsValue.text = getString(R.string.reps_value_format, exercise.defaultReps, exercise.repUnit)
        tvDescription.text = exercise.description
        contentScroll.isVisible = true
    }

    /** Parts of the screen that depend on the running workout. */
    private fun renderSession(exercise: ExerciseEntity, session: ActiveSession?) = with(binding) {
        val inSession = session != null && session.category.name == exercise.category
        cardTracker.isVisible = inSession
        layoutSessionBar.isVisible = inSession
        btnStart.isVisible = !inSession
        if (!inSession || session == null) {
            tvWeightValue.setText(R.string.weight_optional)
            return@with
        }

        val progress = session.items.firstOrNull { it.exercise.id == exercise.id } ?: return@with
        val target = exercise.defaultSets

        // Exercise-level tracker
        tvSetsProgress.text = getString(R.string.sets_completed_format, progress.setsDone, target)
        renderSetDots(progress.setsDone, target)
        btnCompleteSet.isEnabled = progress.setsDone < target
        btnCompleteSet.alpha = if (btnCompleteSet.isEnabled) 1f else 0.5f
        btnCompleteSet.text = if (progress.setsDone < target) {
            getString(R.string.complete_set_format, progress.setsDone + 1)
        } else {
            getString(R.string.all_sets_done)
        }
        btnUndoSet.isEnabled = progress.setsDone > 0
        btnMarkDone.setText(if (progress.isDone) R.string.mark_not_done else R.string.mark_done)
        tvWeightValue.text = progress.weightKg?.let { getString(R.string.weight_kg_format, Formatters.kg(it)) }
            ?: getString(R.string.weight_optional)

        // Fill the weight field once from the saved session value (not on every update,
        // otherwise typing would be overwritten).
        if (!weightFieldInitialized) {
            weightFieldInitialized = true
            progress.weightKg?.let { etWeight.setText(Formatters.kg(it)) }
        }

        // Overall workout progress
        progressSession.max = session.totalCount
        progressSession.setProgressCompat(session.doneCount, true)
        tvSessionProgress.text = getString(R.string.session_progress_format, session.doneCount, session.totalCount)
    }

    /** One circle per set; filled circles are completed sets. */
    private fun renderSetDots(done: Int, total: Int) {
        val container = binding.layoutSetDots
        container.removeAllViews()
        val size = requireContext().dp(26)
        repeat(total) { index ->
            val dot = View(requireContext())
            dot.background = ContextCompat.getDrawable(
                requireContext(),
                if (index < done) R.drawable.bg_set_dot_done else R.drawable.bg_set_dot
            )
            val params = LinearLayout.LayoutParams(size, size)
            params.marginEnd = requireContext().dp(8)
            container.addView(dot, params)
        }
    }
}
