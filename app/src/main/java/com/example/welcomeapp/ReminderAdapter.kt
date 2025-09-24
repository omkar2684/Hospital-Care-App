package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReminderAdapter(
    private val items: List<ReminderListItem>,
    private val onDeleteClick: (Reminder) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_REMINDER = 1
    }

    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dateHeaderText: TextView = itemView.findViewById(R.id.dateHeaderText)
    }

    class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val medicineNameText: TextView = itemView.findViewById(R.id.medicineNameText)
        val dosageDetailsText: TextView = itemView.findViewById(R.id.dosageDetailsText)
        val timeText: TextView = itemView.findViewById(R.id.timeText)
        val notesText: TextView = itemView.findViewById(R.id.notesText)
        val deleteReminderBtn: View = itemView.findViewById(R.id.deleteReminderBtn)
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is ReminderListItem.HeaderItem -> TYPE_HEADER
            is ReminderListItem.ReminderItem -> TYPE_REMINDER
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.reminder_date_header_item, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.reminder_item, parent, false)
            ReminderViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ReminderListItem.HeaderItem -> {
                (holder as HeaderViewHolder).dateHeaderText.text = item.date
            }
            is ReminderListItem.ReminderItem -> {
                val reminder = item.reminder
                (holder as ReminderViewHolder).apply {
                    medicineNameText.text = reminder.medicineName
                    dosageDetailsText.text = reminder.dosageDetails
                    timeText.text = reminder.time
                    notesText.text = reminder.notes
                    deleteReminderBtn.setOnClickListener {
                        onDeleteClick(reminder)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
