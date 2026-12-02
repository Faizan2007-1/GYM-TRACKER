package com.gymtracker.app.adapters

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymtracker.app.R
import com.gymtracker.app.data.entities.ExerciseEntity
import com.gymtracker.app.databinding.ItemExerciseBinding
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.gradientBackground

/** One row of the exercise list, including live progress while a workout is running. */
data class ExerciseRow(
    val exercise: ExerciseEntity,
    val setsDone: Int,
    val isDone: Boolean,
    val sessionActive: Boolean
)

class ExerciseAdapter(
    private val onClick: (ExerciseRow) -> Unit
) : ListAdapter<ExerciseRow, ExerciseAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemExerciseBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val row = getItem(position)
        val exercise = row.exercise
        val category = WorkoutCategory.fromName(exercise.category)
        val context = holder.binding.root.context
        with(holder.binding) {
            ivExerciseIcon.background = category.gradientBackground(0f, GradientDrawable.OVAL)
            ivExerciseIcon.setImageResource(category.iconRes)
            tvExerciseName.text = exercise.name
            tvExerciseSubtitle.text = context.getString(
                R.string.exercise_row_subtitle,
                exercise.defaultSets, exercise.defaultReps, exercise.repUnit, exercise.targetMuscle
            )

            tvSetsStatus.isVisible = row.sessionActive
            tvSetsStatus.text = context.getString(R.string.sets_progress_format, row.setsDone, exercise.defaultSets)

            val icon = if (row.isDone) R.drawable.ic_check_circle else R.drawable.ic_chevron_right
            val tint = if (row.isDone) R.color.accent else R.color.text_secondary
            ivStatus.setImageResource(icon)
            ivStatus.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, tint))

            root.setOnClickListener { onClick(row) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<ExerciseRow>() {
        override fun areItemsTheSame(oldItem: ExerciseRow, newItem: ExerciseRow) =
            oldItem.exercise.id == newItem.exercise.id

        override fun areContentsTheSame(oldItem: ExerciseRow, newItem: ExerciseRow) = oldItem == newItem
    }
}
