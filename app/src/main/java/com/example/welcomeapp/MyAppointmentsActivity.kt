package com.example.welcomeapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyAppointmentsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MyAppointmentsAdapter
    private val bookedSlots = mutableListOf<Slot>()

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_appointments)

        recyclerView = findViewById(R.id.myAppointmentsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = MyAppointmentsAdapter(bookedSlots)
        recyclerView.adapter = adapter

        loadMyAppointments()
    }

    private fun loadMyAppointments() {
        val currentUserId = auth.currentUser?.uid

        if (currentUserId == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("slots")
            .whereEqualTo("bookedBy", currentUserId)
            .get()
            .addOnSuccessListener { result ->
                bookedSlots.clear()
                for (doc in result.documents) {
                    val slot = doc.toObject(Slot::class.java)
                    if (slot != null) {
                        bookedSlots.add(slot)
                    }
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to fetch appointments", Toast.LENGTH_SHORT).show()
            }
    }
}
