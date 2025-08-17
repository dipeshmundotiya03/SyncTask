package com.example.synctask

import com.google.firebase.firestore.Exclude

/**
 * Data class representing a single to-do list.
 * @param id The unique ID of the document from Firestore.
 * @param name The name of the to-do list.
 * @param ownerId The UID of the user who owns the list.
 */
data class TodoList(
    @get:Exclude var id: String = "", // Exclude from Firestore serialization
    val name: String = "",
    val ownerId: String = ""
)
