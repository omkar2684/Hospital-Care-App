package com.example.welcomeapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DoctorSlotsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var slotAdapter: SlotAdapter
    private val slotList = mutableListOf<Slot>()

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_slots)

        recyclerView = findViewById(R.id.slotRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        slotAdapter = SlotAdapter(slotList) { slot ->
            deleteSlot(slot)
        }

        recyclerView.adapter = slotAdapter

        loadSlots()
    }

    private fun loadSlots() {
        val doctorId = auth.currentUser?.uid ?: return
        db.collection("slots")
            .whereEqualTo("doctorId", doctorId)
            .get()
            .addOnSuccessListener { snapshot ->
                slotList.clear()
                for (doc in snapshot.documents) {
                    val slot = doc.toObject(Slot::class.java)
                    slot?.let { slotList.add(it) }
                }
                slotAdapter.notifyDataSetChanged()
            }
    }

    private fun deleteSlot(slot: Slot) {
        db.collection("slots").document(slot.slotId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Slot deleted", Toast.LENGTH_SHORT).show()
                loadSlots()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
            }
    }
}
