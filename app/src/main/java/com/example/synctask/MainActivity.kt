package com.example.synctask


import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.synctask.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore
    private lateinit var todoListAdapter: TodoListAdapter
    private val todoLists = mutableListOf<TodoList>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase Auth
        auth = Firebase.auth

        // Set the toolbar
        setSupportActionBar(binding.toolbar)

        // Setup RecyclerView
        setupRecyclerView()

        // Set click listener for the Floating Action Button
        binding.fabAddList.setOnClickListener {
            showCreateListDialog()
        }

        // Fetch the lists from Firestore
        fetchTodoLists()
    }

    /**
     * Sets up the RecyclerView with a LinearLayoutManager and the adapter.
     */
    private fun setupRecyclerView() {
        // MODIFICATION: Pass the long click listener to the adapter
        todoListAdapter = TodoListAdapter(todoLists) { todoList ->
            showDeleteListConfirmationDialog(todoList)
        }
        binding.recyclerViewTodoLists.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = todoListAdapter
        }
    }
    /**
     * Fetches the to-do lists for the current user from Cloud Firestore.
     */
    private fun fetchTodoLists() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId).collection("todoLists")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    // Handle error
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    todoLists.clear()
                    for (document in snapshots) {
                        val todoList = document.toObject(TodoList::class.java).copy(id = document.id)
                        todoLists.add(todoList)
                    }
                    todoListAdapter.notifyDataSetChanged()
                }
            }
    }

    /**
     * Shows an AlertDialog to get the name for a new to-do list from the user.
     */
    private fun showCreateListDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("New To-Do List")

        val input = EditText(this)
        input.hint = "Enter list name"
        builder.setView(input)

        builder.setPositiveButton("Create") { dialog, _ ->
            val listName = input.text.toString().trim()
            if (listName.isNotEmpty()) {
                createNewList(listName)
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }

    /**
     * Creates a new to-do list document in Cloud Firestore.
     */
    private fun createNewList(listName: String) {
        val userId = auth.currentUser?.uid ?: return
        val newList = TodoList(name = listName, ownerId = userId)

        db.collection("users").document(userId).collection("todoLists")
            .add(newList)
            .addOnSuccessListener {
                // Successfully added list
            }
            .addOnFailureListener {
                // Handle error
            }
    }

    /**
     * Inflates the menu options for the toolbar.
     */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    /**
     * Handles clicks on the menu items.
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sign_out -> {
                signOut()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Signs the current user out and navigates back to the LoginActivity.
     */
    private fun signOut() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun showDeleteListConfirmationDialog(todoList: TodoList) {
        AlertDialog.Builder(this)
            .setTitle("Delete List")
            .setMessage("Are you sure you want to delete the list \"${todoList.name}\"? This will also delete all tasks within it.")
            .setPositiveButton("Delete") { _, _ ->
                deleteTodoList(todoList)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun deleteTodoList(todoList: TodoList) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("todoLists").document(todoList.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "List deleted.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error deleting list: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
