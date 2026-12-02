package com.gymtracker.app.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymtracker.app.databinding.ItemCategoryChipBinding
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.gradientBackground

/** Small category chips for quick access on the dashboard. */
class QuickCategoryAdapter(
    private val onClick: (WorkoutCategory) -> Unit
) : ListAdapter<WorkoutCategory, QuickCategoryAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemCategoryChipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemCategoryChipBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = getItem(position)
        with(holder.binding) {
            ivChipIcon.background = category.gradientBackground(0f, GradientDrawable.OVAL)
            ivChipIcon.setImageResource(category.iconRes)
            tvChipName.text = category.label
            root.setOnClickListener { onClick(category) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<WorkoutCategory>() {
        override fun areItemsTheSame(oldItem: WorkoutCategory, newItem: WorkoutCategory) = oldItem == newItem
        override fun areContentsTheSame(oldItem: WorkoutCategory, newItem: WorkoutCategory) = oldItem == newItem
    }
}
