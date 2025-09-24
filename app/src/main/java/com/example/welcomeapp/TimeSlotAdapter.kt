package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

class TimeSlotAdapter(
    private val slots: MutableList<Slot>
) : RecyclerView.Adapter<TimeSlotAdapter.SlotViewHolder>() {

    private var expandedPosition = RecyclerView.NO_POSITION

    class SlotViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val timeText: TextView = view.findViewById(R.id.timeText)
        val hospitalText: TextView = view.findViewById(R.id.hospitalText)
        val dateText: TextView = view.findViewById(R.id.dateText)
        val doctorNameText: TextView = view.findViewById(R.id.doctorNameText)
        val professionText: TextView = view.findViewById(R.id.professionText)
        val statusText: TextView = view.findViewById(R.id.statusText)
        val expandableLayout: LinearLayout = view.findViewById(R.id.expandableLayout)
        val bookButton: Button = view.findViewById(R.id.bookSlotButton)
        val slotCard: View = view.findViewById(R.id.slotCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_time_slot, parent, false)
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val slot = slots[position]

        holder.timeText.text = slot.time
        holder.hospitalText.text = slot.hospitalName
        holder.dateText.text = slot.date
        holder.doctorNameText.text = "• ${slot.doctorName}"
        holder.professionText.text = "• ${slot.doctorProfession}" // ✅ Correct
        holder.statusText.text = slot.status

        // Update color of status
        if (slot.status == "Available") {
            holder.statusText.setBackgroundColor(0xFFC8E6C9.toInt()) // light green
            holder.statusText.setTextColor(0xFF1B5E20.toInt()) // dark green
        } else {
            holder.statusText.setBackgroundColor(0xFFFFCDD2.toInt()) // light red
            holder.statusText.setTextColor(0xFFC62828.toInt()) // dark red
        }

        // Expand or collapse
        val isExpanded = position == expandedPosition
        holder.expandableLayout.visibility = if (isExpanded && slot.status == "Available") View.VISIBLE else View.GONE
        holder.itemView.isActivated = isExpanded

        // Toggle expand on click
        holder.slotCard.setOnClickListener {
            val oldExpandedPosition = expandedPosition
            expandedPosition = if (isExpanded) RecyclerView.NO_POSITION else position
            notifyItemChanged(oldExpandedPosition)
            notifyItemChanged(position)
        }

        // Booking logic
        holder.bookButton.setOnClickListener {
            val context = holder.itemView.context
            val db = FirebaseFirestore.getInstance()
            val currentUser = FirebaseAuth.getInstance().currentUser

            if (slot.status != "Available") {
                Toast.makeText(context, "This slot is already booked", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val slotRef = db.collection("slots").document(slot.slotId)

            db.runTransaction { transaction ->
                val snapshot = transaction.get(slotRef)
                val currentStatus = snapshot.getString("status")

                if (currentStatus == "Available") {
                    transaction.update(slotRef, mapOf(
                        "status" to "Booked",
                        "bookedBy" to currentUser?.uid
                    ))
                } else {
                    throw FirebaseFirestoreException("Slot already booked", FirebaseFirestoreException.Code.ABORTED)
                }
            }.addOnSuccessListener {
                Toast.makeText(context, "Slot Booked!", Toast.LENGTH_SHORT).show()
                // Update UI
                slot.status = "Booked"
                notifyItemChanged(position)
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to book slot. Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = slots.size
}
