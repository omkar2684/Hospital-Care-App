package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class DoctorDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.doc_dashboard_screen)

        Toast.makeText(this, "Welcome to Doctor Dashboard", Toast.LENGTH_SHORT).show()

        // Profile Card
        findViewById<LinearLayout>(R.id.cardProfile).setOnClickListener {
            startActivity(Intent(this, DocProfileView::class.java))
        }

        // Appointments Card
        findViewById<LinearLayout>(R.id.cardAppointments).setOnClickListener {
            Toast.makeText(this, "Appointments screen coming soon", Toast.LENGTH_SHORT).show()
        }

        // Patient List Card
        findViewById<LinearLayout>(R.id.cardPatients).setOnClickListener {
            startActivity(Intent(this, DoctorPatientListActivity::class.java))
        }


        // ✅ Create Slot Card
        findViewById<LinearLayout>(R.id.cardCreateSlot).setOnClickListener {
            startActivity(Intent(this, CreateSlotActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardAppointments).setOnClickListener {
            startActivity(Intent(this, DoctorSlotsActivity::class.java))
        }


        // Logout Card
        findViewById<LinearLayout>(R.id.cardLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, DoctorLoginActivity::class.java))
            finish()
        }

        // Handle back gesture -> minimize app
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                moveTaskToBack(true)
            }
        })
    }
}
