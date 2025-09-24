package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ChatAdapter(private val messages: List<Message>, private val senderId: String) :
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textMessage: TextView = itemView.findViewById(R.id.messageText)
        val imageMessage: ImageView = itemView.findViewById(R.id.messageImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layout = if (viewType == 1) R.layout.item_message_sent else R.layout.item_message_received
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return MessageViewHolder(view)
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == senderId) 1 else 0
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val msg = messages[position]

        if (!msg.message.isNullOrBlank()) {
            holder.textMessage.visibility = View.VISIBLE
            holder.imageMessage.visibility = View.GONE
            holder.textMessage.text = msg.message
        } else if (!msg.imageUrl.isNullOrBlank()) {
            holder.textMessage.visibility = View.GONE
            holder.imageMessage.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(msg.imageUrl)
                .into(holder.imageMessage)
        } else {
            // If both are missing (edge case), hide both
            holder.textMessage.visibility = View.GONE
            holder.imageMessage.visibility = View.GONE
        }
    }

    override fun getItemCount() = messages.size
}
