package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DoctorPatientListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PatientAdapter
    private val patientList = mutableListOf<Patient>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_patient_list)

        recyclerView = findViewById(R.id.patientRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PatientAdapter(patientList) { selectedPatient ->
            val intent = Intent(this, DoctorChatActivity::class.java).apply {
                putExtra("patientId", selectedPatient.uid)
                putExtra("patientName", selectedPatient.name)
            }
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        fetchPatientsWhoBooked()
    }

    private fun fetchPatientsWhoBooked() {
        val currentDoctorId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("slots")
            .whereEqualTo("doctorId", currentDoctorId)
            .whereEqualTo("status", "Booked")
            .get()
            .addOnSuccessListener { slotDocs ->
                val uniquePatientIds = slotDocs.mapNotNull { it.getString("bookedBy") }.toSet()

                if (uniquePatientIds.isNotEmpty()) {
                    patientList.clear()

                    for (patientId in uniquePatientIds) {
                        db.collection("users")  // assuming your patients are stored in "users"
                            .document(patientId)
                            .get()
                            .addOnSuccessListener { userDoc ->
                                val name = userDoc.getString("name") ?: "Unnamed"
                                val uid = userDoc.getString("uid") ?: patientId
                                val patient = Patient(uid = uid, name = name)

                                // Avoid duplicates
                                if (patientList.none { it.uid == uid }) {
                                    patientList.add(patient)
                                    adapter.notifyDataSetChanged()
                                }
                            }
                    }
                }
            }
    }
}
