package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MyAppointmentsAdapter(private val appointments: List<Slot>) :
    RecyclerView.Adapter<MyAppointmentsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val doctorNameText: TextView = view.findViewById(R.id.doctorName)
        val hospitalText: TextView = view.findViewById(R.id.hospitalName)
        val dateText: TextView = view.findViewById(R.id.dateText)
        val timeText: TextView = view.findViewById(R.id.timeText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_appointment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val slot = appointments[position]
        holder.doctorNameText.text = "Dr. ${slot.doctorName}"
        holder.hospitalText.text = "Hospital: ${slot.hospitalName}"
        holder.dateText.text = "Date: ${slot.date}"
        holder.timeText.text = "Time: ${slot.time}"
    }

    override fun getItemCount() = appointments.size
}
