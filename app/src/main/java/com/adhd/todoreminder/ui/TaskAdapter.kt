package com.adhd.todoreminder.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.adhd.todoreminder.data.Task
import com.adhd.todoreminder.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.Locale

class TaskAdapter(
    private val onCheckedChanged: (Task, Boolean) -> Unit,
    private val onClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DIFF_CALLBACK) {

    private val dateFormat = SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.checkboxDone.setOnCheckedChangeListener(null)
            binding.checkboxDone.isChecked = task.isDone
            binding.textTitle.text = task.title
            binding.textTitle.paintFlags = if (task.isDone) {
                binding.textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            if (task.hasDeadline && task.deadlineAt != null) {
                binding.textDeadline.visibility = android.view.View.VISIBLE
                binding.textDeadline.text = "Due ${dateFormat.format(task.deadlineAt)}"
            } else {
                binding.textDeadline.visibility = android.view.View.GONE
            }

            binding.iconReminder.visibility =
                if (task.reminderEnabled) android.view.View.VISIBLE else android.view.View.GONE
            binding.iconRepeat.visibility =
                if (task.isRepeating) android.view.View.VISIBLE else android.view.View.GONE

            binding.checkboxDone.setOnCheckedChangeListener { _, isChecked ->
                onCheckedChanged(task, isChecked)
            }
            binding.root.setOnClickListener { onClick(task) }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
        }
    }
}
