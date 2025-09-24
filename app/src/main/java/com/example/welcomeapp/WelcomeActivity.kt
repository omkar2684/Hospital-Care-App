package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialize Firebase
        FirebaseApp.initializeApp(this)

        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // 🔍 Check role from SharedPreferences
            val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
            val role = sharedPref.getString("user_role", "patient") // default to patient

            // 🔁 Redirect based on role
            if (role == "doctor") {
                startActivity(Intent(this, DoctorDashboardActivity::class.java))
            } else {
                startActivity(Intent(this, HomeActivity::class.java))
            }

            finish()
            return
        }

        // 🚪 No user logged in → show welcome screen
        setContentView(R.layout.welcome_screen)

        val getStartedButton = findViewById<Button>(R.id.getStartedButton)
        val loginLink = findViewById<TextView>(R.id.loginLink)

        getStartedButton.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }

        loginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
