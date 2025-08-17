package com.example.synctask


import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.synctask.databinding.ActivityTaskBinding
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class TaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskBinding
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private val realtimeDb = Firebase.database.reference // Realtime Database reference
    private lateinit var tasksCollection: CollectionReference
    private lateinit var chatDbRef: DatabaseReference // Reference for chat messages
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var chatAdapter: ChatAdapter // Adapter for chat
    private val chatMessages = mutableListOf<ChatMessage>()
    private val TAG = "TaskActivity"

    private var listId: String? = null
    private var listName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listId = intent.getStringExtra("LIST_ID")
        listName = intent.getStringExtra("LIST_NAME")

        if (listId == null) {
            Log.e(TAG, "No LIST_ID provided. Finishing activity.")
            finish()
            return
        }

        // Initialize chat database reference
        chatDbRef = realtimeDb.child("chats").child(listId!!)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = listName
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val userId = auth.currentUser!!.uid
        tasksCollection = db.collection("users").document(userId)
            .collection("todoLists").document(listId!!)
            .collection("tasks")

        setupRecyclerViews()
        fetchTasks()
        listenForChatMessages()

        binding.buttonAddTask.setOnClickListener {
            val taskDescription = binding.editTextTask.text.toString().trim()
            if (taskDescription.isNotEmpty()) {
                addTask(taskDescription)
                binding.editTextTask.text.clear()
            }
        }

        binding.buttonSendMessage.setOnClickListener {
            val message = binding.editTextChatMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessage(message)
                binding.editTextChatMessage.text.clear()
            }
        }
    }

    private fun setupRecyclerViews() {
        // Setup for Task RecyclerView
        taskAdapter = TaskAdapter(
            onTaskStateChange = { taskId, isChecked -> updateTaskCompletion(taskId, isChecked) },
            onTaskDelete = { taskId -> deleteTask(taskId) }
        )
        binding.recyclerViewTasks.apply {
            layoutManager = LinearLayoutManager(this@TaskActivity)
            adapter = taskAdapter
        }

        // Setup for Chat RecyclerView
        chatAdapter = ChatAdapter(chatMessages)
        binding.recyclerViewChat.apply {
            layoutManager = LinearLayoutManager(this@TaskActivity).apply {
                stackFromEnd = true // New messages appear at the bottom
            }
            adapter = chatAdapter
        }
    }

    private fun fetchTasks() {
        tasksCollection.orderBy("description").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w(TAG, "Listen failed.", e)
                return@addSnapshotListener
            }
            if (snapshots != null) {
                val newTaskList = snapshots.map { document ->
                    document.toObject(Task::class.java).copy(id = document.id)
                }
                taskAdapter.submitList(newTaskList)
            }
        }
    }

    private fun listenForChatMessages() {
        chatDbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                chatMessages.clear()
                for (messageSnapshot in snapshot.children) {
                    val message = messageSnapshot.getValue(ChatMessage::class.java)
                    if (message != null) {
                        chatMessages.add(message)
                    }
                }
                chatAdapter.notifyDataSetChanged()
                binding.recyclerViewChat.scrollToPosition(chatMessages.size - 1) // Scroll to the latest message
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Failed to read chat messages.", error.toException())
            }
        })
    }

    private fun sendMessage(messageText: String) {
        val userId = auth.currentUser?.uid ?: return
        val message = ChatMessage(messageText, userId)
        chatDbRef.push().setValue(message)
    }

    private fun addTask(description: String) {
        val newTask = Task(description = description, isCompleted = false)
        tasksCollection.add(newTask)
    }

    private fun updateTaskCompletion(taskId: String, isChecked: Boolean) {
        tasksCollection.document(taskId).update("isCompleted", isChecked)
    }

    private fun deleteTask(taskId: String) {
        tasksCollection.document(taskId).delete()
    }


    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
