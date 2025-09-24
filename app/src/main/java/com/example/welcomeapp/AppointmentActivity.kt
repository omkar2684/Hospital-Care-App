package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AppointmentActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var slotAdapter: TimeSlotAdapter
    private val slotList = mutableListOf<Slot>()
    private lateinit var btnMyAppointments: Button

    private var currentDoctorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.appointment_screen)

        recyclerView = findViewById(R.id.slotRecyclerView)
        btnMyAppointments = findViewById(R.id.btnMyAppointments)

        recyclerView.layoutManager = LinearLayoutManager(this)
        slotAdapter = TimeSlotAdapter(slotList)
        recyclerView.adapter = slotAdapter

        currentDoctorId = intent.getStringExtra("doctorId")

        if (currentDoctorId != null) {
            Log.d("AppointmentActivity", "Doctor ID: $currentDoctorId")
            loadAllSlots(currentDoctorId!!)
        } else {
            Toast.makeText(this, "No doctor selected", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnMyAppointments.setOnClickListener {
            val intent = Intent(this, MyAppointmentsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadAllSlots(doctorId: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("slots")
            .whereEqualTo("doctorId", doctorId)
            .get()
            .addOnSuccessListener { result ->
                slotList.clear()
                for (doc in result.documents) {
                    val slot = doc.toObject(Slot::class.java)
                    if (slot != null) {
                        slotList.add(slot)
                        Log.d("SlotLoaded", "Slot: ${slot.slotId}, Status: ${slot.status}")
                    }
                }
                slotAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Log.e("FirestoreError", "Failed to fetch slots", it)
                Toast.makeText(this, "Failed to load slots", Toast.LENGTH_SHORT).show()
            }
    }
}
