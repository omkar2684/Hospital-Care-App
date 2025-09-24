package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DoctorLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var patientLoginButton: Button
    private lateinit var signupLink: TextView
    private lateinit var socialLoginButton: Button
    private lateinit var rememberMeCheckbox: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.doctor_login_screen)

        // Firebase setup
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // UI references
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        signupLink = findViewById(R.id.signupLink)
        socialLoginButton = findViewById(R.id.socialLoginButton)
        rememberMeCheckbox = findViewById(R.id.rememberMeCheckbox)
        patientLoginButton = findViewById(R.id.patientLoginButton)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginButton.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    loginButton.isEnabled = true

                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                        fetchDoctorProfile(uid)
                    } else {
                        Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        patientLoginButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        signupLink.setOnClickListener {
            startActivity(Intent(this, DoctorRegistrationActivity::class.java))
        }

        socialLoginButton.setOnClickListener {
            Toast.makeText(this, "Google Sign-In not implemented", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchDoctorProfile(uid: String) {
        firestore.collection("doctors").document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val userType = document.getString("userType")
                    Log.d("DoctorLogin", "Fetched userType: $userType")

                    if (userType != "doctor") {
                        Toast.makeText(this, "Please use the Patient login screen.", Toast.LENGTH_SHORT).show()
                        auth.signOut()
                        return@addOnSuccessListener
                    }

                    // ✅ Save doctor role to SharedPreferences
                    val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    sharedPref.edit().putString("user_role", "doctor").apply()

                    val name = document.getString("name") ?: "Doctor"
                    Toast.makeText(this, "Welcome Dr. $name", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, DoctorDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                } else {
                    Toast.makeText(this, "Doctor profile not found", Toast.LENGTH_SHORT).show()
                    auth.signOut()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile: ${it.message}", Toast.LENGTH_SHORT).show()
                auth.signOut()
            }
    }
}
