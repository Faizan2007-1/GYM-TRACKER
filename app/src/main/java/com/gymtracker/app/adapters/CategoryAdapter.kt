package com.gymtracker.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gymtracker.app.R
import com.gymtracker.app.databinding.ItemCategoryBinding
import com.gymtracker.app.utils.WorkoutCategory
import com.gymtracker.app.utils.dp
import com.gymtracker.app.utils.gradientBackground
import com.gymtracker.app.viewmodel.CategoryItem

/** Big gradient category cards on the Workouts screen. */
class CategoryAdapter(
    private val onClick: (WorkoutCategory) -> Unit
) : ListAdapter<CategoryItem, CategoryAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val category = item.category
        val context = holder.binding.root.context
        with(holder.binding) {
            categoryRoot.background = category.gradientBackground(context.dp(24).toFloat())
            ivCategoryIcon.setImageResource(category.iconRes)
            tvCategoryName.text = category.label
            tvCategoryTagline.text = category.tagline
            tvCategoryCount.text = context.getString(R.string.exercise_count_format, item.exerciseCount)
            categoryRoot.setOnClickListener { onClick(category) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<CategoryItem>() {
        override fun areItemsTheSame(oldItem: CategoryItem, newItem: CategoryItem) =
            oldItem.category == newItem.category

        override fun areContentsTheSame(oldItem: CategoryItem, newItem: CategoryItem) = oldItem == newItem
    }
}
