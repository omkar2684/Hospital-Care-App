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

class HomeActivity : AppCompatActivity() {

    private lateinit var profileNameText: TextView
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_screen)

        // Reference to the name text in the header
        profileNameText = findViewById(R.id.profileName)

        // Load user name into header
        loadUserName()

        // Navigate to CalendarActivity from "Schedule Reminder"
        findViewById<LinearLayout>(R.id.scheduleReminderRow).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        // Navigate to AppointmentActivity from "Check Appointment"
        findViewById<LinearLayout>(R.id.recentappoinmentRow).setOnClickListener {
            startActivity(Intent(this, MyAppointmentsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.messagesRow).setOnClickListener {
            startActivity(Intent(this, PatientChatListActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.settingsRow).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Bottom nav: Navigate to ServiceActivity from "Add"
        findViewById<LinearLayout>(R.id.navServices).setOnClickListener {
            startActivity(Intent(this, ServiceActivity::class.java))
        }

        // Bottom nav: Navigate to CalendarActivity
        findViewById<LinearLayout>(R.id.navCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }

        // Bottom nav: "More" popup with Profile & Settings
        findViewById<LinearLayout>(R.id.moreButton).setOnClickListener { view ->
            showMoreOptions(view)
        }

        // Header click → ViewProfileActivity
        findViewById<LinearLayout>(R.id.profileHeader).setOnClickListener {
            startActivity(Intent(this, ViewProfileActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.recentMedicineRow).setOnClickListener {
            startActivity(Intent(this, RemindersActivity::class.java))
        }

    }

    private fun loadUserName() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "User"
                profileNameText.text = name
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
