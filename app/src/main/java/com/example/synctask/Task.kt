package com.example.synctask


import com.google.firebase.firestore.Exclude

/**
 * Data class representing a single task within a to-do list.
 * @param id The unique ID of the document from Firestore.
 * @param description The text of the task.
 * @param isCompleted Whether the task has been completed or not.
 */
data class Task(
    @get:Exclude var id: String = "",
    val description: String = "",
    val isCompleted: Boolean = false
)