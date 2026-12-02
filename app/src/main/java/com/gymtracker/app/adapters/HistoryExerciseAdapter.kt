package com.gymtracker.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymtracker.app.R
import com.gymtracker.app.data.entities.SessionExerciseEntity
import com.gymtracker.app.databinding.ItemHistoryExerciseBinding
import com.gymtracker.app.utils.Formatters

/** Exercises performed inside one saved workout (history details screen). */
class HistoryExerciseAdapter :
    ListAdapter<SessionExerciseEntity, HistoryExerciseAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemHistoryExerciseBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemHistoryExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.binding.root.context
        with(holder.binding) {
            tvName.text = item.exerciseName
            val sets = context.getString(
                R.string.session_exercise_format,
                item.setsCompleted, item.targetSets, item.reps, item.repUnit
            )
            val weight = item.weightKg?.let {
                context.getString(R.string.session_exercise_weight_format, Formatters.kg(it))
            }.orEmpty()
            tvDetail.text = sets + weight
            ivDone.isVisible = item.isCompleted
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<SessionExerciseEntity>() {
        override fun areItemsTheSame(oldItem: SessionExerciseEntity, newItem: SessionExerciseEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: SessionExerciseEntity, newItem: SessionExerciseEntity) =
            oldItem == newItem
    }
}
