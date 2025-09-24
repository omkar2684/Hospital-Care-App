package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PatientChatListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PatientChatListAdapter

    private val doctorList = mutableListOf<Doctor>()
    private val db = FirebaseFirestore.getInstance()
    private val currentPatientId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_chat_list) // ✅ Correct layout

        recyclerView = findViewById(R.id.chatDoctorListRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PatientChatListAdapter(doctorList) { doctor ->
            if (!doctor.uid.isNullOrEmpty()) {
                val intent = Intent(this, PatientChatActivity::class.java)
                intent.putExtra("receiverId", doctor.uid)         // ✅ Matches what ChatActivity expects
                intent.putExtra("receiverName", doctor.name)      // ✅ Used for toolbar title etc.
                Log.d("PatientChatList", "Opening chat with doctor: ${doctor.name}, UID: ${doctor.uid}")
                startActivity(intent)
            } else {
                Log.e("PatientChatList", "Doctor UID is missing!")
            }
        }
        recyclerView.adapter = adapter

        if (currentPatientId == null) {
            Log.e("PatientChatList", "Patient not logged in")
            finish()
            return
        }

        loadDoctorsFromChatsAndAppointments()
    }

    private fun loadDoctorsFromChatsAndAppointments() {
        val contactedDoctorIds = mutableSetOf<String>()

        // ✅ Get doctors the patient has messaged
        db.collection("messages")
            .whereEqualTo("senderId", currentPatientId)
            .get()
            .addOnSuccessListener { sentMessages ->
                for (doc in sentMessages) {
                    contactedDoctorIds.add(doc.getString("receiverId") ?: "")
                }

                db.collection("messages")
                    .whereEqualTo("receiverId", currentPatientId)
                    .get()
                    .addOnSuccessListener { receivedMessages ->
                        for (doc in receivedMessages) {
                            contactedDoctorIds.add(doc.getString("senderId") ?: "")
                        }

                        // ✅ Also include doctors the patient has booked with
                        db.collection("slots")
                            .whereEqualTo("bookedBy", currentPatientId)
                            .get()
                            .addOnSuccessListener { slots ->
                                for (slot in slots) {
                                    contactedDoctorIds.add(slot.getString("doctorId") ?: "")
                                }

                                fetchDoctorsByIds(contactedDoctorIds.filter { it.isNotEmpty() })
                            }
                    }
            }
    }

    private fun fetchDoctorsByIds(doctorIds: List<String>) {
        if (doctorIds.isEmpty()) return

        db.collection("doctors")
            .whereIn("uid", doctorIds)
            .get()
            .addOnSuccessListener { docs ->
                doctorList.clear()
                for (doc in docs) {
                    val doctor = doc.toObject(Doctor::class.java).copy(uid = doc.id) // ✅ ensure uid is set
                    doctorList.add(doctor)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
