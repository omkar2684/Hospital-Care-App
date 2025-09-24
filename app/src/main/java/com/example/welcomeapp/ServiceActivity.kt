package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ServiceActivity : AppCompatActivity() {

    private lateinit var profileNameText: TextView
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.service_screen)

        // Load user name into header
        profileNameText = findViewById(R.id.profileName)
        loadUserName()

        // 🧑‍⚕️ Profile click
        findViewById<LinearLayout>(R.id.profileHeader).setOnClickListener {
            startActivity(Intent(this, ViewProfileActivity::class.java))
        }

        // 🔹 Bottom Nav Clicks
        findViewById<LinearLayout>(R.id.navServices).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.navDashboard).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java)) // Dashboard goes to Home
        }

        findViewById<LinearLayout>(R.id.navCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.moreButton).setOnClickListener { view ->
            showMoreOptions(view)
        }

        // 🔹 Services Cards Navigation
        findViewById<LinearLayout>(R.id.doctorCard).setOnClickListener {
            startActivity(Intent(this, SearchDoctorActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.medicineCard).setOnClickListener {
            startActivity(Intent(this, MedicineActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.mapsCard).setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }

        // You can add more service card listeners here as needed
    }

    private fun loadUserName() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "User"
                profileNameText.text = name
            }
            .addOnFailureListener {
                profileNameText.text = "User"
            }
    }

    private fun showMoreOptions(view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.more_menu, popup.menu)
        popup.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.menu_profile -> {
                    startActivity(Intent(this, ViewProfileActivity::class.java))
                    true
                }
                R.id.menu_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}
