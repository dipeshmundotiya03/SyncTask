package com.example.synctask

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.synctask.databinding.ItemTaskBinding

// MODIFICATION: The adapter now extends ListAdapter for efficient updates.
class TaskAdapter(
    // Listener for checking/unchecking a task
    private val onTaskStateChange: (String, Boolean) -> Unit,
    // NEW: Listener for deleting a task
    private val onTaskDelete: (String) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        // MODIFICATION: Get the current item using the ListAdapter's method.
        val task = getItem(position)

        holder.binding.checkBoxTask.text = task.description
        holder.binding.checkBoxTask.setOnCheckedChangeListener(null)
        holder.binding.checkBoxTask.isChecked = task.isCompleted
        updateTextStyle(holder, task.isCompleted)

        // Listener for the checkbox
        holder.binding.checkBoxTask.setOnCheckedChangeListener { _, isChecked ->
            onTaskStateChange(task.id, isChecked)
        }

        // NEW: Listener for the delete button
        holder.binding.buttonDeleteTask.setOnClickListener {
            onTaskDelete(task.id)
        }
    }

    private fun updateTextStyle(holder: TaskViewHolder, isCompleted: Boolean) {
        if (isCompleted) {
            holder.binding.checkBoxTask.paintFlags = holder.binding.checkBoxTask.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.binding.checkBoxTask.paintFlags = holder.binding.checkBoxTask.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }
}

// NEW: This class tells the ListAdapter how to calculate changes between lists.
class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
    override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
        // Items are the same if they have the same ID.
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
        // Contents are the same if all their properties are equal.
        return oldItem == newItem
    }
}

