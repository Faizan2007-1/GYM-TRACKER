package com.gymtracker.app.ui.workouts

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.gymtracker.app.R
import com.gymtracker.app.adapters.CategoryAdapter
import com.gymtracker.app.databinding.FragmentWorkoutsBinding
import com.gymtracker.app.utils.NavArgs
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.utils.safeNavigate
import com.gymtracker.app.viewmodel.WorkoutsViewModel

/** Screen 2: the six workout categories. */
class WorkoutsFragment : Fragment(R.layout.fragment_workouts) {

    private var _binding: FragmentWorkoutsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WorkoutsViewModel by viewModels { gymFactory() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentWorkoutsBinding.bind(view)

        val adapter = CategoryAdapter { category ->
            findNavController().safeNavigate(
                R.id.exerciseListFragment,
                bundleOf(NavArgs.CATEGORY to category.name)
            )
        }
        binding.rvCategories.adapter = adapter
        observe(viewModel.categories) { adapter.submitList(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
