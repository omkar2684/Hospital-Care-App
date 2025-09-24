package com.example.welcomeapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class CreateSlotActivity : AppCompatActivity() {

    private lateinit var dateEditText: EditText
    private lateinit var timeEditText: EditText
    private lateinit var hospitalEditText: EditText
    private lateinit var createSlotButton: Button

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private var doctorId: String = ""
    private var doctorName: String = ""
    private var doctorProfession: String = ""
    private var hospitalName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_slot)

        // Initialize Firebase
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Bind UI components
        dateEditText = findViewById(R.id.dateEditText)
        timeEditText = findViewById(R.id.timeEditText)
        hospitalEditText = findViewById(R.id.hospitalEditText)
        createSlotButton = findViewById(R.id.createSlotButton)

        // Load doctor details from Firestore
        loadDoctorDetails()

        // Show pickers
        dateEditText.setOnClickListener { showDatePicker() }
        timeEditText.setOnClickListener { showTimePicker() }

        // Create slot on button click
        createSlotButton.setOnClickListener {
            createSlot()
        }
    }

    private fun loadDoctorDetails() {
        val currentUid = auth.currentUser?.uid
        if (currentUid == null) {
            Toast.makeText(this, "Doctor not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("doctors").document(currentUid).get().addOnSuccessListener { doc ->
            if (doc != null && doc.exists()) {
                doctorId = doc.id
                doctorName = doc.getString("name") ?: "Doctor"
                hospitalName = doc.getString("hospitalName") ?: ""
                doctorProfession = doc.getString("profession") ?: ""

                hospitalEditText.setText(hospitalName)
            } else {
                Toast.makeText(this, "Doctor profile not found", Toast.LENGTH_SHORT).show()
                finish()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load doctor data", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, day ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, day)
                }
                val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                dateEditText.setText(format.format(selectedDate.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.datePicker.minDate = System.currentTimeMillis()
        datePicker.show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val timePicker = TimePickerDialog(
            this,
            { _, hour, minute ->
                val selectedTime = String.format("%02d:%02d", hour, minute)
                timeEditText.setText(selectedTime)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePicker.show()
    }

    private fun createSlot() {
        val date = dateEditText.text.toString().trim()
        val time = timeEditText.text.toString().trim()

        if (date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please select both date and time", Toast.LENGTH_SHORT).show()
            return
        }

        val slotId = UUID.randomUUID().toString()
        val slot = hashMapOf(
            "slotId" to slotId,
            "doctorId" to doctorId,
            "doctorName" to doctorName,
            "doctorProfession" to doctorProfession, // ✅ NEW FIELD
            "hospitalName" to hospitalName,
            "date" to date,
            "time" to time,
            "status" to "Available",
            "bookedBy" to null,
            "bookedByName" to null
        )

        createSlotButton.isEnabled = false

        db.collection("slots").document(slotId).set(slot)
            .addOnSuccessListener {
                Toast.makeText(this, "Slot created successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                createSlotButton.isEnabled = true
                Toast.makeText(this, "Failed to create slot", Toast.LENGTH_SHORT).show()
            }
    }
}
