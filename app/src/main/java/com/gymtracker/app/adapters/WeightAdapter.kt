package com.gymtracker.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymtracker.app.R
import com.gymtracker.app.data.entities.WeightRecordEntity
import com.gymtracker.app.databinding.ItemWeightBinding
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.Formatters
import com.gymtracker.app.viewmodel.WeightRow

class WeightAdapter(
    private val onDelete: (WeightRecordEntity) -> Unit
) : ListAdapter<WeightRow, WeightAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemWeightBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemWeightBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val row = getItem(position)
        val context = holder.binding.root.context
        with(holder.binding) {
            tvWeight.text = context.getString(R.string.weight_kg_format, Formatters.kg(row.record.weightKg))
            tvDate.text = DateUtils.formatUtcDate(row.record.recordDate)
            // The oldest entry has nothing to compare with, so its change chip is hidden.
            tvDelta.isVisible = row.deltaKg != null
            row.deltaKg?.let { tvDelta.text = context.getString(R.string.delta_format, Formatters.signedKg(it)) }
            btnDelete.setOnClickListener { onDelete(row.record) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<WeightRow>() {
        override fun areItemsTheSame(oldItem: WeightRow, newItem: WeightRow) =
            oldItem.record.id == newItem.record.id

        override fun areContentsTheSame(oldItem: WeightRow, newItem: WeightRow) = oldItem == newItem
    }
}
