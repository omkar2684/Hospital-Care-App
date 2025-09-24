package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.welcomeapp.R
import com.example.welcomeapp.Doctor

class DoctorChatListAdapter(
    private val doctors: List<Doctor>,
    private val onMessageClick: (Doctor) -> Unit
) : RecyclerView.Adapter<DoctorChatListAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.doctorNameText)
        val specialization: TextView = view.findViewById(R.id.doctorSpecializationText)
        val messageButton: Button = view.findViewById(R.id.messageButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_doctor_chat_user, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = doctors.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val doctor = doctors[position]
        holder.name.text = doctor.name
        holder.specialization.text = doctor.profession
        holder.messageButton.setOnClickListener {
            onMessageClick(doctor)
        }
    }
}
