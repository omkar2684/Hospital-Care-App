package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DoctorProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.doctor_profile_screen)

        val doctor = intent.getParcelableExtra<Doctor>("doctor")

        if (doctor != null) {
            Log.d("DoctorProfile", "Doctor received: $doctor")
            Log.d("DoctorProfile", "Doctor UID: ${doctor.uid}")
            Log.d("DoctorProfile", "Doctor Name: ${doctor.name}")
            Log.d("DoctorProfile", "Doctor Profession: ${doctor.profession}")

            findViewById<TextView>(R.id.doctorName).text = doctor.name
            findViewById<TextView>(R.id.doctorSpecialization).text = doctor.profession
            findViewById<TextView>(R.id.doctorLocation).text = doctor.hospitalName
            findViewById<TextView>(R.id.doctorAdditionalInfo).text =
                "Experience: ${doctor.experience}\nClinic Type: ${doctor.hospitalType}\nTiming: ${doctor.workHours}"

            // Book Appointment button
            findViewById<Button>(R.id.bookAppointmentButton).setOnClickListener {
                val intent = Intent(this, AppointmentActivity::class.java)
                intent.putExtra("doctorId", doctor.uid)
                Log.d("DoctorProfile", "Navigating to AppointmentActivity with UID: ${doctor.uid}")
                startActivity(intent)
            }

            // Message button
            // Message button
            findViewById<Button>(R.id.messageButton).setOnClickListener {
                if (!doctor.uid.isNullOrEmpty()) {
                    val intent = Intent(this, PatientChatActivity::class.java)
                    intent.putExtra("receiverId", doctor.uid)         // ✅ correct key
                    intent.putExtra("receiverName", doctor.name)      // ✅ correct key
                    Log.d("DoctorProfile", "Navigating to ChatActivity with doctor: ${doctor.uid}")
                    startActivity(intent)
                } else {
                    Log.e("DoctorProfile", "Doctor UID is null or empty")
                }
            }



        } else {
            Log.e("DoctorProfile", "No doctor received in intent!")
            finish()
        }
    }
}
