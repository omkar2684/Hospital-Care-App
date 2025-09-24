package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : AppCompatActivity() {

    private lateinit var calendarView: CalendarView
    private lateinit var eventRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: CalendarEventAdapter
    private lateinit var profileNameText: TextView
    private val events = mutableListOf<CalendarEvent>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.calendar_screen)

        calendarView = findViewById(R.id.calendarView)
        eventRecyclerView = findViewById(R.id.eventRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        profileNameText = findViewById(R.id.profileName)

        adapter = CalendarEventAdapter(events)
        eventRecyclerView.layoutManager = LinearLayoutManager(this)
        eventRecyclerView.adapter = adapter

        loadUserName()

        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)

            val sdfSlot = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val formattedSlotDate = sdfSlot.format(calendar.time)

            val sdfDosage = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val formattedDosageDate = sdfDosage.format(calendar.time)

            fetchEventsForDate(currentUserId, formattedSlotDate, formattedDosageDate)
        }

        findViewById<Button>(R.id.addMedicineButton).setOnClickListener {
            startActivity(Intent(this, DosageActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.profileHeader).setOnClickListener {
            startActivity(Intent(this, ViewProfileActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.navServices).setOnClickListener {
            startActivity(Intent(this, ServiceActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.navDashboard).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.moreButton).setOnClickListener { view ->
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

    private fun loadUserName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "User"
                profileNameText.text = name
            }
    }

    private fun fetchEventsForDate(userId: String, slotDate: String, dosageDate: String) {
        val db = FirebaseFirestore.getInstance()
        events.clear()
        adapter.notifyDataSetChanged()
        progressBar.visibility = View.VISIBLE

        db.collection("slots")
            .whereEqualTo("bookedBy", userId)
            .whereEqualTo("date", slotDate)
            .get()
            .addOnSuccessListener { slotDocs ->
                for (doc in slotDocs) {
                    val doctorName = doc.getString("doctorName") ?: "Doctor"
                    val time = doc.getString("time") ?: ""
                    events.add(CalendarEvent("🩺 Appointment with $doctorName", time))
                }

                db.collection("dosages")
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("date", dosageDate)
                    .get()
                    .addOnSuccessListener { dosageDocs ->
                        for (doc in dosageDocs) {
                            val medName = doc.getString("medicineName") ?: "Medicine"
                            val time = doc.getString("time") ?: ""
                            events.add(CalendarEvent("💊 $medName", time))
                        }

                        if (events.isEmpty()) {
                            events.add(CalendarEvent("No events or reminders on this day.", ""))
                        }

                        adapter.notifyDataSetChanged()
                        progressBar.visibility = View.GONE
                    }
                    .addOnFailureListener {
                        progressBar.visibility = View.GONE
                        Toast.makeText(this, "Failed to fetch dosages.", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to fetch appointments.", Toast.LENGTH_SHORT).show()
            }
    }
}
