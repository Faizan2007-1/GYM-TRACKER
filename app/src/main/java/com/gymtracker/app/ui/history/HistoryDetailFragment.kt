package com.gymtracker.app.ui.history

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gymtracker.app.R
import com.gymtracker.app.adapters.HistoryExerciseAdapter
import com.gymtracker.app.databinding.FragmentHistoryDetailBinding
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.NavArgs
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.dp
import com.gymtracker.app.utils.gradientBackground
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.viewmodel.HistoryDetailViewModel
import com.gymtracker.app.viewmodel.SessionDetail

/** Details of one saved workout. */
class HistoryDetailFragment : Fragment(R.layout.fragment_history_detail) {

    private var _binding: FragmentHistoryDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryDetailViewModel by viewModels { gymFactory() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHistoryDetailBinding.bind(view)

        viewModel.load(requireArguments().getLong(NavArgs.SESSION_ID))

        val adapter = HistoryExerciseAdapter()
        binding.rvSessionExercises.adapter = adapter

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnDelete.setOnClickListener { confirmDelete() }

        observe(viewModel.detail) { detail ->
            if (detail != null) {
                render(detail)
                adapter.submitList(detail.exercises)
            }
        }
        observe(viewModel.notFound) { notFound ->
            if (notFound) {
                Toast.makeText(requireContext(), R.string.not_found, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
        observe(viewModel.deleted) { deleted ->
            if (deleted) findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(detail: SessionDetail) = with(binding) {
        val session = detail.session
        val category = WorkoutCategory.fromName(session.category)

        hero.background = category.gradientBackground(requireContext().dp(24).toFloat())
        ivHeroIcon.setImageResource(category.iconRes)
        tvHeroTitle.text = category.label
        tvHeroDate.text = DateUtils.formatDateTime(session.finishedAt)
        tvHeroStatus.setText(if (session.isFullyCompleted) R.string.status_completed else R.string.status_partial)
        tvDuration.text = DateUtils.formatDuration(session.durationSeconds)
        tvExercisesCount.text = "${session.completedExercises}/${session.totalExercises}"
        contentScroll.isVisible = true
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_workout_title)
            .setMessage(R.string.delete_workout_message)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteSession() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
