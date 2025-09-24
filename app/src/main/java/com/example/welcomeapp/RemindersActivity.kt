package com.example.welcomeapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class RemindersActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ReminderAdapter
    private val groupedItems = mutableListOf<ReminderListItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminders)

        recyclerView = findViewById(R.id.reminderRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ReminderAdapter(groupedItems) { reminder ->
            deleteReminder(reminder)
        }

        recyclerView.adapter = adapter

        fetchReminders()
    }

    private fun fetchReminders() {
        val db = FirebaseFirestore.getInstance()
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

        if (currentUserId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("dosages")
            .whereEqualTo("userId", currentUserId)
            .get()
            .addOnSuccessListener { result ->
                val reminders = result.mapNotNull { it.toObject(Reminder::class.java) }

                // Group reminders by date
                val groupedMap = reminders.groupBy { it.date }

                // Sort by date ascending
                val sortedDates = groupedMap.keys.sorted()

                // Rebuild the grouped list with headers and reminder items
                groupedItems.clear()
                for (date in sortedDates) {
                    val formattedHeader = formatDateHeader(date)
                    groupedItems.add(ReminderListItem.HeaderItem(formattedHeader))
                    groupedMap[date]?.forEach { reminder ->
                        groupedItems.add(ReminderListItem.ReminderItem(reminder))
                    }
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Failed to load reminders: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteReminder(reminder: Reminder) {
        val db = FirebaseFirestore.getInstance()
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

        if (currentUserId == null) return

        db.collection("dosages")
            .whereEqualTo("userId", currentUserId)
            .whereEqualTo("medicineName", reminder.medicineName)
            .whereEqualTo("date", reminder.date)
            .whereEqualTo("time", reminder.time)
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    db.collection("dosages").document(document.id).delete()
                }
                Toast.makeText(this, "Reminder deleted", Toast.LENGTH_SHORT).show()
                fetchReminders()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Delete failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatDateHeader(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
            if (date != null) outputFormat.format(date) else dateString
        } catch (e: Exception) {
            dateString
        }
    }
}
