package com.example.synctask


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.synctask.databinding.ItemChatMessageBinding
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ChatAdapter(private val messages: List<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(val binding: ItemChatMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        val currentUser = Firebase.auth.currentUser

        // Show a shortened user ID
        val senderDisplay = if (message.senderId == currentUser?.uid) {
            "You"
        } else {
            "User: ${message.senderId.take(6)}..."
        }

        holder.binding.textViewSender.text = senderDisplay
        holder.binding.textViewMessage.text = message.messageText
    }

    override fun getItemCount() = messages.size
}
