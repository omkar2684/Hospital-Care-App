package com.example.welcomeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DoctorAdapter(
    private var doctorList: MutableList<Doctor>,
    private val onDoctorClick: (Doctor) -> Unit
) : RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder>() {

    inner class DoctorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val doctorName: TextView = itemView.findViewById(R.id.doctorName)
        private val doctorProfession: TextView = itemView.findViewById(R.id.doctorProfession)
        private val doctorHospital: TextView = itemView.findViewById(R.id.doctorHospital)

        fun bind(doctor: Doctor) {
            doctorName.text = doctor.name
            doctorProfession.text = doctor.profession
            doctorHospital.text = doctor.hospitalName

            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onDoctorClick(doctorList[position])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_doctor_card, parent, false)
        return DoctorViewHolder(view)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        holder.bind(doctorList[position])
    }

    override fun getItemCount(): Int = doctorList.size

    fun updateList(newList: List<Doctor>) {
        doctorList.clear()
        doctorList.addAll(newList)
        notifyDataSetChanged()
    }
}
