package com.gymtracker.app.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymtracker.app.R
import com.gymtracker.app.data.entities.WorkoutSessionEntity
import com.gymtracker.app.databinding.ItemHistoryBinding
import com.gymtracker.app.utils.DateUtils
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.gradientBackground

class HistoryAdapter(
    private val onClick: (WorkoutSessionEntity) -> Unit
) : ListAdapter<WorkoutSessionEntity, HistoryAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val session = getItem(position)
        val category = WorkoutCategory.fromName(session.category)
        val context = holder.binding.root.context
        with(holder.binding) {
            ivCategoryIcon.background = category.gradientBackground(0f, GradientDrawable.OVAL)
            ivCategoryIcon.setImageResource(category.iconRes)
            tvCategory.text = category.label
            tvDate.text = DateUtils.formatDateTime(session.finishedAt)
            tvMeta.text = context.getString(
                R.string.history_meta_format,
                session.completedExercises, session.totalExercises,
                DateUtils.formatDuration(session.durationSeconds)
            )
            if (session.isFullyCompleted) {
                tvStatus.setText(R.string.status_completed)
                tvStatus.setBackgroundResource(R.drawable.bg_chip_success)
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.accent))
            } else {
                tvStatus.setText(R.string.status_partial)
                tvStatus.setBackgroundResource(R.drawable.bg_chip)
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            }
            root.setOnClickListener { onClick(session) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<WorkoutSessionEntity>() {
        override fun areItemsTheSame(oldItem: WorkoutSessionEntity, newItem: WorkoutSessionEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: WorkoutSessionEntity, newItem: WorkoutSessionEntity) =
            oldItem == newItem
    }
}
