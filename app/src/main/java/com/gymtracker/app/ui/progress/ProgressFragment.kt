package com.gymtracker.app.ui.progress

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gymtracker.app.R
import com.gymtracker.app.adapters.WeightAdapter
import com.gymtracker.app.data.entities.WeightRecordEntity
import com.gymtracker.app.databinding.FragmentProgressBinding
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.Formatters
import com.gymtracker.app.utils.WeightValidator
import com.gymtracker.app.utils.gymFactory
import com.gymtracker.app.utils.observe
import com.gymtracker.app.viewmodel.ProgressEvent
import com.gymtracker.app.viewmodel.ProgressState
import com.gymtracker.app.viewmodel.ProgressViewModel

/** Screen 4: log body weight, see the trend chart and the saved history. */
class ProgressFragment : Fragment(R.layout.fragment_progress) {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProgressViewModel by viewModels { gymFactory() }
    private lateinit var adapter: WeightAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProgressBinding.bind(view)

        adapter = WeightAdapter { record -> confirmDelete(record) }
        binding.rvWeights.adapter = adapter

        with(binding.chartEmpty) {
            ivEmptyIcon.setImageResource(R.drawable.ic_chart)
            tvEmptyTitle.setText(R.string.chart_empty_title)
            tvEmptyMessage.setText(R.string.chart_empty_message)
        }

        binding.etDate.setOnClickListener { showDatePicker() }
        binding.tilDate.setEndIconOnClickListener { showDatePicker() }
        binding.btnSaveWeight.setOnClickListener { saveWeight() }
        binding.etWeight.doAfterTextChanged { binding.tilWeight.error = null }
        binding.etWeight.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                saveWeight()
                true
            } else {
                false
            }
        }

        observe(viewModel.state) { render(it) }
        observe(viewModel.selectedDate) { date ->
            binding.etDate.setText(DateUtils.formatUtcDate(date))
            binding.tilDate.error = null
        }
        observe(viewModel.events) { handleEvent(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun saveWeight() {
        viewModel.saveWeight(binding.etWeight.text?.toString())
    }

    private fun render(state: ProgressState) = with(binding) {
        val hasData = state.rows.isNotEmpty()

        tvCurrent.text = state.currentKg?.let { getString(R.string.weight_kg_format, Formatters.kg(it)) } ?: "--"
        tvStart.text = state.startKg?.let { getString(R.string.weight_kg_format, Formatters.kg(it)) } ?: "--"
        tvChange.text = state.changeKg?.let { getString(R.string.delta_format, Formatters.signedKg(it)) } ?: "--"

        weightChart.isVisible = hasData
        tvChartSubtitle.isVisible = hasData
        chartEmpty.root.isVisible = !hasData
        tvChartSubtitle.text = getString(R.string.weight_trend_subtitle, state.chartPoints.size)
        weightChart.setData(state.chartPoints)

        adapter.submitList(state.rows)
        rvWeights.isVisible = hasData
        tvWeightEmpty.isVisible = !hasData
    }

    private fun handleEvent(event: ProgressEvent) {
        when (event) {
            is ProgressEvent.InvalidWeight -> binding.tilWeight.error = when (event.error) {
                WeightValidator.Error.EMPTY -> getString(R.string.error_weight_empty)
                WeightValidator.Error.NOT_A_NUMBER -> getString(R.string.error_weight_invalid)
                WeightValidator.Error.OUT_OF_RANGE ->
                    getString(R.string.error_weight_range, WeightValidator.MIN_BODY_KG, WeightValidator.MAX_BODY_KG)
            }
            ProgressEvent.FutureDate -> binding.tilDate.error = getString(R.string.error_future_date)
            ProgressEvent.Saved -> {
                binding.etWeight.text?.clear()
                binding.etWeight.clearFocus()
                WindowCompat.getInsetsController(requireActivity().window, binding.etWeight)
                    .hide(WindowInsetsCompat.Type.ime())
                Toast.makeText(requireContext(), R.string.weight_saved, Toast.LENGTH_SHORT).show()
            }
            ProgressEvent.SaveFailed ->
                Toast.makeText(requireContext(), R.string.error_save_weight, Toast.LENGTH_LONG).show()
        }
    }

    private fun showDatePicker() {
        if (childFragmentManager.findFragmentByTag(DATE_PICKER_TAG) != null) return // ignore double taps
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now()) // no future dates
            .build()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setSelection(viewModel.selectedDate.value)
            .setCalendarConstraints(constraints)
            .build()
        picker.addOnPositiveButtonClickListener { viewModel.setDate(it) }
        picker.show(childFragmentManager, DATE_PICKER_TAG)
    }

    private fun confirmDelete(record: WeightRecordEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_weight_title)
            .setMessage(getString(R.string.delete_weight_message, DateUtils.formatUtcDate(record.recordDate)))
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteWeight(record.id) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private companion object {
        const val DATE_PICKER_TAG = "weight_date_picker"
    }
}
