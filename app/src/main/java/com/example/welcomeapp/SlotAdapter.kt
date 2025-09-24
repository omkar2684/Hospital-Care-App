package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SlotAdapter(
    private val slots: List<Slot>,
    private val onDeleteClick: (Slot) -> Unit
) : RecyclerView.Adapter<SlotAdapter.SlotViewHolder>() {

    class SlotViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val slotInfo: TextView = view.findViewById(R.id.slotInfo)
        val deleteBtn: Button = view.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_slot, parent, false)
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val slot = slots[position]
        holder.slotInfo.text = "Date: ${slot.date}\nTime: ${slot.time}\nStatus: ${slot.status}" +
                if (slot.bookedBy != null) "\nBooked By: ${slot.bookedBy}" else ""

        holder.deleteBtn.setOnClickListener {
            onDeleteClick(slot)
        }
    }

    override fun getItemCount(): Int = slots.size
}
