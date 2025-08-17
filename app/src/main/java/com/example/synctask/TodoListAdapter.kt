package com.example.synctask

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.synctask.databinding.ItemTodoListBinding

class TodoListAdapter(
    private val todoLists: List<TodoList>,
    // NEW: Add a listener for long clicks
    private val onTodoListLongClicked: (TodoList) -> Unit
) : RecyclerView.Adapter<TodoListAdapter.TodoListViewHolder>() {

    class TodoListViewHolder(binding: ItemTodoListBinding) : RecyclerView.ViewHolder(binding.root) {
        val listNameTextView: TextView = binding.textViewListName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoListViewHolder {
        val binding = ItemTodoListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TodoListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoListViewHolder, position: Int) {
        val currentList = todoLists[position]
        holder.listNameTextView.text = currentList.name

        // This is the existing listener for a regular click
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, TaskActivity::class.java).apply {
                putExtra("LIST_ID", currentList.id)
                putExtra("LIST_NAME", currentList.name)
            }
            context.startActivity(intent)
        }

        // NEW: Add a listener for a long click
        holder.itemView.setOnLongClickListener {
            onTodoListLongClicked(currentList)
            true // Return true to indicate the event was handled
        }
    }

    override fun getItemCount() = todoLists.size
}
