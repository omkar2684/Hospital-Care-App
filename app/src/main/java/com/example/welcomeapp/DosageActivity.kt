package com.example.welcomeapp

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class DosageActivity : AppCompatActivity() {

    private lateinit var medicineName: EditText
    private lateinit var dosageDetails: EditText
    private lateinit var notes: EditText
    private lateinit var datePickerButton: Button
    private lateinit var timePickerButton: Button
    private lateinit var saveButton: Button
    private lateinit var navigateToPrescriptionButton: Button

    private var selectedCalendar: Calendar? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var pendingReminderTitle: String? = null
    private var pendingReminderMessage: String? = null
    private var pendingReminderTime: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dosage_screen)

        medicineName = findViewById(R.id.medicineName)
        dosageDetails = findViewById(R.id.dosageDetails)
        notes = findViewById(R.id.notes)
        datePickerButton = findViewById(R.id.datePickerButton)
        timePickerButton = findViewById(R.id.timePickerButton)
        saveButton = findViewById(R.id.saveDosageButton)
        navigateToPrescriptionButton = findViewById(R.id.navigateToPrescription)

        // Inside onCreate, after other findViewById assignments
        findViewById<Button>(R.id.recommendedDosage).setOnClickListener {
            startActivity(Intent(this, PatientChatListActivity::class.java))
        }


        selectedCalendar = Calendar.getInstance()

        datePickerButton.setOnClickListener {
            val c = Calendar.getInstance()
            val dpd = DatePickerDialog(this, { _, y, m, d ->
                selectedCalendar?.set(Calendar.YEAR, y)
                selectedCalendar?.set(Calendar.MONTH, m)
                selectedCalendar?.set(Calendar.DAY_OF_MONTH, d)
                val formatted = String.format("%02d/%02d/%04d", d, m + 1, y)
                datePickerButton.text = formatted
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))

            // 🔒 Prevent selecting past dates
            dpd.datePicker.minDate = System.currentTimeMillis() - 1000

            dpd.show()
        }


        timePickerButton.setOnClickListener {
            val c = Calendar.getInstance()
            val tpd = TimePickerDialog(this, { _, h, m ->
                selectedCalendar?.set(Calendar.HOUR_OF_DAY, h)
                selectedCalendar?.set(Calendar.MINUTE, m)
                selectedCalendar?.set(Calendar.SECOND, 0)
                val formatted = String.format("%02d:%02d", h, m)
                timePickerButton.text = formatted
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true)
            tpd.show()
        }

        saveButton.setOnClickListener {
            val uid = auth.currentUser?.uid
            if (uid == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val medName = medicineName.text.toString().trim()
            val dosage = dosageDetails.text.toString().trim()
            val noteText = notes.text.toString().trim()

            if (medName.isEmpty() || dosage.isEmpty()
                || datePickerButton.text == "Select Date"
                || timePickerButton.text == "Select Time"
            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedCalendar!!.time)
            val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(selectedCalendar!!.time)

            val data = hashMapOf(
                "medicineName" to medName,
                "dosageDetails" to dosage,
                "notes" to noteText,
                "date" to date,
                "time" to time,
                "userId" to uid,
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("dosages")
                .add(data)
                .addOnSuccessListener {
                    pendingReminderTitle = medName
                    pendingReminderMessage = dosage
                    pendingReminderTime = selectedCalendar!!.timeInMillis

                    Toast.makeText(this, "Dosage saved", Toast.LENGTH_SHORT).show()
                    requestNotificationPermissionOrSchedule()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to save dosage", Toast.LENGTH_SHORT).show()
                }
        }

        // Handle navigate to reminders list
        navigateToPrescriptionButton.setOnClickListener {
            val intent = Intent(this, RemindersActivity::class.java)
            startActivity(intent)
        }

        createNotificationChannel()
    }

    private fun requestNotificationPermissionOrSchedule() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
                return
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
                Toast.makeText(this, "Allow exact alarms to enable reminders", Toast.LENGTH_LONG).show()
                return
            }
        }

        sendScheduledReminder()
    }

    private fun sendScheduledReminder() {
        if (pendingReminderTitle != null && pendingReminderMessage != null && pendingReminderTime != null) {
            scheduleNotification(pendingReminderTitle!!, pendingReminderMessage!!, pendingReminderTime!!)
            finish()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestNotificationPermissionOrSchedule()
        }
    }

    private fun scheduleNotification(title: String, message: String, timeInMillis: Long) {
        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("message", message)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "reminder_channel",
                "Dosage Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for medicine dosage reminders"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
