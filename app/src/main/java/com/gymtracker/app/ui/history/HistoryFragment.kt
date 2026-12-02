package com.gymtracker.app.ui.history

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.gymtracker.app.R
import com.gymtracker.app.adapters.HistoryAdapter
import com.gymtracker.app.databinding.FragmentHistoryBinding
import com.gymtracker.app.utils.NavArgs
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.utils.safeNavigate
import com.gymtracker.app.viewmodel.HistoryViewModel

/** Screen 5: all saved workouts, newest first. */
class HistoryFragment : Fragment(R.layout.fragment_history) {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by viewModels { gymFactory() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHistoryBinding.bind(view)

        val adapter = HistoryAdapter { session ->
            findNavController().safeNavigate(
                R.id.historyDetailFragment,
                bundleOf(NavArgs.SESSION_ID to session.id)
            )
        }
        binding.rvHistory.adapter = adapter

        with(binding.emptyState) {
            ivEmptyIcon.setImageResource(R.drawable.ic_history)
            tvEmptyTitle.setText(R.string.history_empty_title)
            tvEmptyMessage.setText(R.string.history_empty_message)
        }

        observe(viewModel.sessions) { sessions ->
            // null = still loading: show neither the list nor the empty state
            binding.emptyState.root.isVisible = sessions != null && sessions.isEmpty()
            binding.rvHistory.isVisible = sessions != null && sessions.isNotEmpty()
            adapter.submitList(sessions.orEmpty())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
