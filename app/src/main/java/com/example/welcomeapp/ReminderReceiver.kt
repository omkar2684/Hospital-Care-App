package com.example.welcomeapp

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {

        Log.d("ReminderReceiver", "Received broadcast")
        Toast.makeText(context, "Reminder Triggered", Toast.LENGTH_SHORT).show()

        val title = intent.getStringExtra("title") ?: "Medicine Reminder"
        val message = intent.getStringExtra("message") ?: "Time to take your medicine."

        val builder = NotificationCompat.Builder(context, "reminder_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your custom icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager = NotificationManagerCompat.from(context)

        // 🔐 Check for POST_NOTIFICATIONS permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // Log, or skip notification since permission not granted
                return
            }
        }

        // ✅ Safe to post the notification
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
